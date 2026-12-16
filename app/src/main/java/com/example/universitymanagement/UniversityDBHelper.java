package com.example.universitymanagement;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

/** SQLite persists student records in the application's private storage. */
public class UniversityDBHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME="UniversityDB";
    public static final String TABLE_NAME="Students";
    public static final String COL_ID="StudentID";
    public static final String COL_NAME="StudentName";
    public static final String COL_EMAIL="Email";
    public static final String COL_DEPARTMENT="Department";
    public UniversityDBHelper(Context context){super(context,DATABASE_NAME,null,1);}

    @Override public void onCreate(SQLiteDatabase db) {
        // TEXT IDs preserve leading zeros as shown in the assignment (001, 002).
        db.execSQL("CREATE TABLE "+TABLE_NAME+" ("+
                COL_ID+" TEXT PRIMARY KEY NOT NULL, "+
                COL_NAME+" TEXT NOT NULL, "+
                COL_EMAIL+" TEXT NOT NULL, "+
                COL_DEPARTMENT+" TEXT NOT NULL)");
        // Fictional starter data, inserted once on the first creation of the database.
        db.insertOrThrow(TABLE_NAME,null,values(new Student("001","Iqra Asghar","iqra@example.com","CS")));
        db.insertOrThrow(TABLE_NAME,null,values(new Student("002","Sara Ahmed","sara@example.com","IT")));
        db.insertOrThrow(TABLE_NAME,null,values(new Student("003","Zain Ul Abidin","zain@example.com","SE")));
    }
    @Override public void onUpgrade(SQLiteDatabase db,int oldVersion,int newVersion) {
        // Version 1 is the only schema. A future version should add an explicit migration.
        throw new IllegalStateException("Missing migration from "+oldVersion+" to "+newVersion);
    }
    private static ContentValues values(Student student) {
        ContentValues v=new ContentValues();
        v.put(COL_ID,student.getId());v.put(COL_NAME,student.getName());
        v.put(COL_EMAIL,student.getEmail());v.put(COL_DEPARTMENT,student.getDepartment());
        return v;
    }

    // CREATE: duplicate IDs return false; records are never silently overwritten.
    public boolean insertStudent(Student student) {
        return getWritableDatabase().insertWithOnConflict(TABLE_NAME,
                null,values(student),SQLiteDatabase.CONFLICT_IGNORE)!=-1;
    }
    // READ: query all rows, close the Cursor and provide data to RecyclerView.
    public ArrayList<Student> getAllStudents() {
        ArrayList<Student> results=new ArrayList<>();
        try(Cursor cursor=getReadableDatabase().query(TABLE_NAME,
                new String[]{COL_ID,COL_NAME,COL_EMAIL,COL_DEPARTMENT},
                null,null,null,null,COL_ID+" COLLATE NOCASE ASC")) {
            while(cursor.moveToNext()){
                results.add(new Student(cursor.getString(0),cursor.getString(1),
                        cursor.getString(2),cursor.getString(3)));
            }
        }
        return results;
    }
    public Student getStudentById(String id) {
        try(Cursor cursor=getReadableDatabase().query(TABLE_NAME,
                new String[]{COL_ID,COL_NAME,COL_EMAIL,COL_DEPARTMENT},
                COL_ID+"=?",new String[]{id},null,null,null)){
            return cursor.moveToFirst()?new Student(cursor.getString(0),cursor.getString(1),
                    cursor.getString(2),cursor.getString(3)):null;
        }
    }
    // UPDATE: the Student ID identifies the existing record.
    public boolean updateStudent(Student student) {
        ContentValues v=values(student);
        v.remove(COL_ID);
        return getWritableDatabase().update(TABLE_NAME,v,
                COL_ID+"=?",new String[]{student.getId()})>0;
    }
    // DELETE: uses a parameterized Student ID selection.
    public boolean deleteStudent(String id) {
        return getWritableDatabase().delete(TABLE_NAME,COL_ID+"=?",new String[]{id})>0;
    }
}
