package com.example.universitymanagement;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

/** Session state is stored privately and cleared on sign out. */
final class SessionStore {
    private final SharedPreferences preferences;
    SessionStore(Context context){preferences=context.getSharedPreferences("campus_session",Context.MODE_PRIVATE);}
    long accountId(){return preferences.getLong("accountId",-1);}
    void signIn(long id){preferences.edit().putLong("accountId",id).apply();}
    void signOut(){preferences.edit().remove("accountId").apply();}
    static boolean require(Activity activity){
        SessionStore session=new SessionStore(activity);
        if(session.accountId()>0)return true;
        openLogin(activity);return false;
    }
    static void openLogin(Activity activity){
        Intent intent=new Intent(activity,AuthActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);activity.finish();
    }
}
