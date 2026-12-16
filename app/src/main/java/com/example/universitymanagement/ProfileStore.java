package com.example.universitymanagement;

import android.content.Context;

/** Reads the active student's name, email and registration from SQLite. */
final class ProfileStore {
    private final Context context;
    private final SessionStore session;
    private Account student;
    ProfileStore(Context c){context=c.getApplicationContext();session=new SessionStore(context);reload();}
    private void reload(){
        UniversityDBHelper db=new UniversityDBHelper(context);
        try{student=db.getAccount(session.accountId());}finally{db.close();}
    }
    String name(){return student==null?"Iqra Asghar":student.name;}
    String registration(){return student==null?"Not provided":student.registration;}
    String email(){return student==null?"":student.email;}
    boolean save(String name,String registration){
        UniversityDBHelper db=new UniversityDBHelper(context);boolean changed;
        try{changed=db.updateAccount(session.accountId(),name,registration);}finally{db.close();}
        if(changed)reload();return changed;
    }
}
