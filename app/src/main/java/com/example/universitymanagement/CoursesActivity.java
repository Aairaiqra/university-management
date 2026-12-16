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

/** Exactly five course names in an ArrayList displayed with ListView / ArrayAdapter. */
public class CoursesActivity extends Activity {
    private final ArrayList<String> courses=new ArrayList<>(Arrays.asList(
            "Mobile Application Development","Operating Systems","Computer Networks",
            "Database Management Systems","Artificial Intelligence"));
    private final String[] summaries={
        "Build native Android applications using Java, layouts, Activities and data storage.",
        "Explore processes, scheduling, memory management and operating system design.",
        "Understand network layers, routing, protocols and communication between devices.",
        "Learn database modelling, SQL and reliable storage of structured data.",
        "Study intelligent systems, search and machine learning fundamentals."
    };
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root=Ui.col(this);root.setBackgroundColor(Ui.BG);
        Ui.toolBar(root,"My courses",this::finish);
        LinearLayout page=Ui.page(this);
        page.addView(Ui.hero(this,"My courses","Five subjects to explore this semester.",155));
        Ui.gap(page,20);
        page.addView(Ui.section(this,"Course list"));Ui.gap(page,9);
        ListView list=new ListView(this);list.setId(R.id.course_list);
        list.setDivider(new ColorDrawable(Color.TRANSPARENT));list.setDividerHeight(Ui.dp(this,9));
        list.setSelector(new ColorDrawable(0x221769D1));
        // ArrayAdapter converts each String into the row XML's TextView.
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,R.layout.row_course,R.id.course_name,courses);
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent,view,position,id)->new AlertDialog.Builder(this)
                .setTitle(courses.get(position)).setMessage(summaries[position])
                .setPositiveButton("Done",null).show());
        page.addView(list,new LinearLayout.LayoutParams(-1,0,1));
        root.addView(page,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
    }
}
