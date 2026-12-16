package com.example.universitymanagement;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import java.util.ArrayList;
import java.util.Arrays;

/** Five course names in an ArrayList, displayed using a native ListView and ArrayAdapter. */
public class CoursesActivity extends Activity {
    private final ArrayList<String> courses=new ArrayList<>(Arrays.asList(
            "Mobile Application Development","Operating Systems","Computer Networks",
            "Database Management Systems","Artificial Intelligence"));
    private final String[] summaries={
        "Build native Android applications using Java, layouts, Activities and local data storage.",
        "Explore processes, scheduling, memory management and operating system design.",
        "Understand network layers, routing, protocols and communication between devices.",
        "Learn database modelling, SQL and reliable storage of structured data.",
        "Study intelligent systems, search and machine learning fundamentals."
    };
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        if(!SessionStore.require(this))return;
        LinearLayout root=Ui.col(this);root.setBackgroundColor(Ui.BG);Ui.toolBar(root,"My courses",this::finish);
        ListView list=new ListView(this);list.setId(R.id.course_list);list.setClipToPadding(false);
        Ui.pad(list,Ui.side(this),12,Ui.side(this),14);
        list.setDivider(new ColorDrawable(Color.TRANSPARENT));list.setDividerHeight(Ui.dp(this,8));
        list.setSelector(new ColorDrawable(0x221769D1));
        // Put the introduction in the ListView header so all content remains scrollable on small screens.
        LinearLayout header=Ui.col(this);
        header.addView(Ui.hero(this,"Five courses","Explore your subjects and tap a course to read its details.",120,R.drawable.art_courses));
        Ui.gap(header,12);header.addView(Ui.section(this,"Course list"));
        Ui.gap(header,4);header.addView(Ui.text(this,"Select any course",13,Ui.MUTED,false));Ui.gap(header,8);
        list.addHeaderView(header,null,false);
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,R.layout.row_course,R.id.course_name,courses);
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent,view,position,id)->{
            int index=position-list.getHeaderViewsCount();
            if(index>=0&&index<courses.size())new AlertDialog.Builder(this)
                .setTitle(courses.get(index)).setMessage(summaries[index])
                .setPositiveButton("Done",null).show();
        });
        root.addView(list,new LinearLayout.LayoutParams(-1,0,1));
        root.addView(Ui.bottomNav(this,Navigation.COURSES));setContentView(root);
    }
}
