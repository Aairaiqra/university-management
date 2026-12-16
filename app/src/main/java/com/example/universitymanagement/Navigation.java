package com.example.universitymanagement;

import android.app.Activity;
import android.content.Intent;

final class Navigation {
    static final String HOME="home", COURSES="courses", RECORDS="records", PROFILE="profile";
    static final String EXTRA_DESTINATION="destination";
    static final String PORTFOLIO_URL="https://iqra-asghar-portfolio.vercel.app/";
    private Navigation() {}
    static void go(Activity from,String destination) {
        if(from instanceof MainActivity) {
            ((MainActivity)from).navigate(destination);
            return;
        }
        if((from instanceof CoursesActivity && COURSES.equals(destination))
                ||(from instanceof StudentRecordsActivity && RECORDS.equals(destination)))return;
        Intent intent=new Intent(from,MainActivity.class);
        intent.putExtra(EXTRA_DESTINATION,destination);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
        from.startActivity(intent);
        from.finish();
    }
}
