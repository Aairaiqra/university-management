package com.example.universitymanagement;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.fragment.app.Fragment;

public class HomeFragment extends Fragment {
    @Override public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle state){
        MainActivity activity=(MainActivity)requireActivity();
        LinearLayout page=Ui.page(activity);
        String name=new ProfileStore(activity).name().trim();
        String first=name.isEmpty()?"student":name.split("\\s+")[0];
        page.addView(Ui.hero(activity,"Welcome, "+first+"!","Your courses, profile and student records, all in one place.",152));
        Ui.gap(page,17);
        page.addView(Ui.section(activity,"Academic services"));Ui.gap(page,10);
        LinearLayout quick=Ui.row(activity);quick.setGravity(android.view.Gravity.TOP);
        LinearLayout courses=Ui.dashboardCard(activity,R.drawable.ic_book,"My courses","5 course subjects",activity::openCourses);
        LinearLayout records=Ui.dashboardCard(activity,R.drawable.ic_id,"Student registration","Add or edit records",activity::openRecords);
        if(activity.getResources().getConfiguration().fontScale>1.24f){
            page.addView(courses);Ui.gap(page,8);page.addView(records);
        }else{
            LinearLayout.LayoutParams firstCard=new LinearLayout.LayoutParams(0,-2,1);
            firstCard.rightMargin=Ui.dp(activity,8);quick.addView(courses,firstCard);
            quick.addView(records,new LinearLayout.LayoutParams(0,-2,1));
            page.addView(quick,Ui.lp(-1,-2));
        }
        Ui.gap(page,17);page.addView(Ui.section(activity,"Account & campus"));Ui.gap(page,9);
        page.addView(Ui.shortcut(activity,R.drawable.ic_user,"My profile","View or update student information",()->activity.navigate(Navigation.PROFILE)));
        Ui.gap(page,8);
        page.addView(Ui.shortcut(activity,R.drawable.ic_globe,"Iqra Asghar Portfolio","View projects and achievements",activity::openWebsite));
        return Ui.scroll(activity,page);
    }
}
