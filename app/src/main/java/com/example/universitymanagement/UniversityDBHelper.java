package com.example.universitymanagement;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Locale;

/** UniversityDB stores local accounts and their student registration records. */
public class UniversityDBHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME="UniversityDB";
    public static final String TABLE_NAME="Students";
    public static final String COL_ID="StudentID", COL_NAME="StudentName", COL_EMAIL="Email", COL_DEPARTMENT="Department";
    private static final String COL_OWNER="OwnerID";
    private static final String ACCOUNTS="Accounts";
    private final SessionStore session;
    public UniversityDBHelper(Context context){
        super(context.getApplicationContext(),DATABASE_NAME,null,2);
        session=new SessionStore(context);
    }
    private void createStudents(SQLiteDatabase db){
        db.execSQL("CREATE TABLE "+TABLE_NAME+" ("+
                COL_OWNER+" INTEGER NOT NULL, "+
                COL_ID+" TEXT NOT NULL, "+COL_NAME+" TEXT NOT NULL, "+
                COL_EMAIL+" TEXT NOT NULL, "+COL_DEPARTMENT+" TEXT NOT NULL, "+
                "PRIMARY KEY ("+COL_OWNER+","+COL_ID+"))");
    }
    private void createAccounts(SQLiteDatabase db){
        db.execSQL("CREATE TABLE IF NOT EXISTS "+ACCOUNTS+" ("+
                "AccountID INTEGER PRIMARY KEY AUTOINCREMENT, Name TEXT NOT NULL, "+
                "Email TEXT COLLATE NOCASE UNIQUE NOT NULL, Registration TEXT COLLATE NOCASE UNIQUE NOT NULL, "+
                "PasswordSalt BLOB NOT NULL, PasswordHash BLOB NOT NULL, HashAlgorithm TEXT NOT NULL, "+
                "HashIterations INTEGER NOT NULL)");
    }
    @Override public void onCreate(SQLiteDatabase db){
        createStudents(db);createAccounts(db);
        // Sample records are assigned to the first local account, not every account.
        addSample(db,new Student("001","Iqra Asghar","iqra@example.com","CS"));
        addSample(db,new Student("002","Sara Ahmed","sara@example.com","IT"));
        addSample(db,new Student("003","Zain Ul Abidin","zain@example.com","SE"));
    }
    private void addSample(SQLiteDatabase db,Student student){
        ContentValues v=values(student);v.put(COL_OWNER,0);db.insertOrThrow(TABLE_NAME,null,v);
    }
    @Override public void onUpgrade(SQLiteDatabase db,int oldVersion,int newVersion){
        if(oldVersion<2){
            // The old app had no accounts. Keep its records for the first account created.
            db.execSQL("ALTER TABLE Students RENAME TO Students_v1");
            createStudents(db);createAccounts(db);
            db.execSQL("INSERT INTO Students (OwnerID,StudentID,StudentName,Email,Department) "+
                    "SELECT 0,StudentID,StudentName,Email,Department FROM Students_v1");
            db.execSQL("DROP TABLE Students_v1");
        }
    }
    private long owner(){
        long id=session.accountId();
        if(id<=0)throw new IllegalStateException("A local account is required");
        return id;
    }
    private static ContentValues values(Student student){
        ContentValues v=new ContentValues();
        v.put(COL_ID,student.getId());v.put(COL_NAME,student.getName());v.put(COL_EMAIL,student.getEmail());
        v.put(COL_DEPARTMENT,student.getDepartment());return v;
    }

    // Register a new local account and preserve any records from the older version.
    Account createAccount(String name,String email,String registration,char[] password)throws GeneralSecurityException{
        PasswordTools.Hash hash=PasswordTools.create(password);
        String address=email.trim().toLowerCase(Locale.ROOT);
        SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try{
            ContentValues values=new ContentValues();values.put("Name",name);values.put("Email",address);
            values.put("Registration",registration);values.put("PasswordSalt",hash.salt);
            values.put("PasswordHash",hash.value);values.put("HashAlgorithm",hash.algorithm);values.put("HashIterations",hash.iterations);
            long id=db.insertWithOnConflict(ACCOUNTS,null,values,SQLiteDatabase.CONFLICT_IGNORE);
            if(id==-1)return null;
            ContentValues assignment=new ContentValues();assignment.put(COL_OWNER,id);
            db.update(TABLE_NAME,assignment,COL_OWNER+"=?",new String[]{"0"});
            db.setTransactionSuccessful();return new Account(id,name,address,registration);
        }finally{db.endTransaction();java.util.Arrays.fill(hash.value,(byte)0);}
    }
    // Sign in using a password hash; no plain-text password is saved.
    Account authenticate(String email,char[] password)throws GeneralSecurityException{
        try(Cursor c=getReadableDatabase().query(ACCOUNTS,
                new String[]{"AccountID","Name","Email","Registration","PasswordSalt","PasswordHash","HashAlgorithm","HashIterations"},
                "Email=?",new String[]{email.trim().toLowerCase(Locale.ROOT)},null,null,null)){
            if(!c.moveToFirst())return null;
            if(!PasswordTools.matches(password,c.getBlob(4),c.getBlob(5),c.getString(6),c.getInt(7)))return null;
            return new Account(c.getLong(0),c.getString(1),c.getString(2),c.getString(3));
        }
    }
    Account getAccount(long id){
        try(Cursor c=getReadableDatabase().query(ACCOUNTS,new String[]{"AccountID","Name","Email","Registration"},
                "AccountID=?",new String[]{String.valueOf(id)},null,null,null)){
            return c.moveToFirst()?new Account(c.getLong(0),c.getString(1),c.getString(2),c.getString(3)):null;
        }
    }
    boolean updateAccount(long id,String name,String registration){
        ContentValues v=new ContentValues();v.put("Name",name);v.put("Registration",registration);
        return getWritableDatabase().updateWithOnConflict(ACCOUNTS,v,"AccountID=?",
                new String[]{String.valueOf(id)},SQLiteDatabase.CONFLICT_IGNORE)>0;
    }

    // CREATE
    public boolean insertStudent(Student student){
        ContentValues v=values(student);v.put(COL_OWNER,owner());
        return getWritableDatabase().insertWithOnConflict(TABLE_NAME,null,v,SQLiteDatabase.CONFLICT_IGNORE)!=-1;
    }
    // READ
    public ArrayList<Student> getAllStudents(){
        ArrayList<Student> results=new ArrayList<>();
        try(Cursor cursor=getReadableDatabase().query(TABLE_NAME,new String[]{COL_ID,COL_NAME,COL_EMAIL,COL_DEPARTMENT},
                COL_OWNER+"=?",new String[]{String.valueOf(owner())},null,null,COL_ID+" COLLATE NOCASE ASC")){
            while(cursor.moveToNext())results.add(new Student(cursor.getString(0),cursor.getString(1),cursor.getString(2),cursor.getString(3)));
        }
        return results;
    }
    public Student getStudentById(String id){
        try(Cursor cursor=getReadableDatabase().query(TABLE_NAME,new String[]{COL_ID,COL_NAME,COL_EMAIL,COL_DEPARTMENT},
                COL_OWNER+"=? AND "+COL_ID+"=?",new String[]{String.valueOf(owner()),id},null,null,null)){
            return cursor.moveToFirst()?new Student(cursor.getString(0),cursor.getString(1),cursor.getString(2),cursor.getString(3)):null;
        }
    }
    // UPDATE: only a record belonging to the current account can be changed.
    public boolean updateStudent(Student student){
        ContentValues v=values(student);v.remove(COL_ID);
        return getWritableDatabase().update(TABLE_NAME,v,COL_OWNER+"=? AND "+COL_ID+"=?",
                new String[]{String.valueOf(owner()),student.getId()})>0;
    }
    // DELETE: Student ID identifies the record inside the current account.
    public boolean deleteStudent(String id){
        return getWritableDatabase().delete(TABLE_NAME,COL_OWNER+"=? AND "+COL_ID+"=?",
                new String[]{String.valueOf(owner()),id})>0;
    }
}
