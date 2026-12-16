package com.example.universitymanagement;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.fragment.app.Fragment;

/** Dashboard: every card has an explicit destination and description. */
public class HomeFragment extends Fragment {
    @Override public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle state){
        MainActivity activity=(MainActivity)requireActivity();
        LinearLayout page=Ui.page(activity);
        String name=new ProfileStore(activity).name().trim();
        String first=name.isEmpty()?"student":name.split("\\s+")[0];
        page.addView(Ui.hero(activity,"Welcome, "+first+"!","Manage your courses, profile and student registrations.",136));
        Ui.gap(page,15);
        page.addView(Ui.section(activity,"Campus services"));Ui.gap(page,9);
        page.addView(Ui.shortcut(activity,R.drawable.ic_book,"My courses","View 5 course names and subject details",0xFFF8FBFF,Ui.WHITE,Ui.BLUE,activity::openCourses));
        Ui.gap(page,8);
        page.addView(Ui.shortcut(activity,R.drawable.ic_people,"Student registration","Save, view, update and delete student records",0xFFEAF2FF,Ui.COBALT,0xFFD5E5FF,activity::openRecords));
        Ui.gap(page,8);
        page.addView(Ui.shortcut(activity,R.drawable.ic_user,"My profile","View or edit your name and registration number",Ui.WHITE,Ui.COBALT,Ui.SKY,()->activity.navigate(Navigation.PROFILE)));
        Ui.gap(page,8);
        page.addView(Ui.shortcut(activity,R.drawable.ic_globe,"University website","Open the official university site",0xFFF3F9FF,Ui.OCEAN,Ui.TEALBLUE,activity::openWebsite));
        Ui.gap(page,12);
        LinearLayout note=Ui.card(activity);
        note.addView(Ui.text(activity,"Student data",14,Ui.BLUE,true));
        Ui.gap(note,3);note.addView(Ui.text(activity,"Your registration records are stored locally on your device.",13,Ui.MUTED,false));
        page.addView(note);return Ui.scroll(activity,page);
    }
}
