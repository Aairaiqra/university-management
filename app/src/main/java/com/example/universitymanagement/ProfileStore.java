package com.example.universitymanagement;

import android.content.Context;
import android.content.SharedPreferences;

/** Separate lightweight preferences for the currently signed-in demo profile. */
final class ProfileStore {
    private final SharedPreferences prefs;
    ProfileStore(Context c) { prefs=c.getSharedPreferences("student_profile",Context.MODE_PRIVATE); }
    String name(){return prefs.getString("name","Ayesha Malik");}
    String registration(){return prefs.getString("registration","BSCS-001");}
    void save(String name,String registration){
        prefs.edit().putString("name",name).putString("registration",registration).apply();
    }
}
