package com.example.universitymanagement;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

/** Home screen is a Fragment, not a separate Activity. */
public class HomeFragment extends Fragment {
    @Override public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle state) {
        MainActivity activity=(MainActivity)requireActivity();
        LinearLayout page=Ui.page(activity);
        String name=new ProfileStore(activity).name().trim();
        String first=name.isEmpty()?"student":name.split("\\s+")[0];
        page.addView(Ui.hero(activity,"Welcome,\n"+first,"Your university essentials in one place.",174));
        Ui.gap(page,19);
        LinearLayout stats=Ui.row(activity);
        LinearLayout courses=Ui.card(activity);
        courses.addView(Ui.icon(activity,R.drawable.ic_book,Ui.BLUE,24));
        Ui.gap(courses,7);courses.addView(Ui.text(activity,"5",26,Ui.NAVY,true));
        courses.addView(Ui.text(activity,"Courses",13,Ui.MUTED,false));
        Ui.clickable(courses,Ui.WHITE,Ui.LINE,18,activity::openCourses);
        Ui.addWeighted(stats,courses,10);
        LinearLayout data=Ui.card(activity);
        data.addView(Ui.icon(activity,R.drawable.ic_people,Ui.BLUE,24));
        Ui.gap(data,7);data.addView(Ui.text(activity,"Manage",21,Ui.NAVY,true));
        data.addView(Ui.text(activity,"Student records",13,Ui.MUTED,false));
        Ui.clickable(data,Ui.WHITE,Ui.LINE,18,activity::openRecords);
        Ui.addWeighted(stats,data,0);
        page.addView(stats,Ui.lp(-1,-2));Ui.gap(page,22);
        page.addView(Ui.section(activity,"Quick access"));Ui.gap(page,11);
        page.addView(Ui.shortcut(activity,R.drawable.ic_book,"My courses","Browse your five university courses",activity::openCourses));
        Ui.gap(page,9);
        page.addView(Ui.shortcut(activity,R.drawable.ic_people,"Student registration","Add, view, update or delete records",activity::openRecords));
        Ui.gap(page,9);
        page.addView(Ui.shortcut(activity,R.drawable.ic_user,"My profile","View your student information",activity::openProfileActivity));
        Ui.gap(page,9);
        page.addView(Ui.shortcut(activity,R.drawable.ic_globe,"University website","Open the official website",activity::openWebsite));
        Ui.gap(page,14);
        TextView note=Ui.text(activity,"Your student records are stored on this device.",12,Ui.MUTED,false);
        page.addView(note);
        return Ui.scroll(activity,page);
    }
}
