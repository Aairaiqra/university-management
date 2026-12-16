package com.example.universitymanagement;

import android.app.Activity;
import android.os.Bundle;
import android.widget.LinearLayout;

/** Receives the explicit Intent data sent by MainActivity. */
public class ProfileActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        String name=getIntent().getStringExtra(MainActivity.EXTRA_NAME);
        String reg=getIntent().getStringExtra(MainActivity.EXTRA_REGISTRATION);
        if(name==null)name="Student";
        if(reg==null)reg="Not provided";
        LinearLayout root=Ui.col(this);root.setBackgroundColor(Ui.BG);
        Ui.toolBar(root,"Student profile",this::finish);
        LinearLayout page=Ui.page(this);
        page.addView(Ui.hero(this,"Student profile","Your campus identity at a glance.",160));Ui.gap(page,20);
        LinearLayout card=Ui.card(this);
        card.addView(Ui.iconTile(this,R.drawable.ic_id));Ui.gap(card,10);
        card.addView(Ui.text(this,"Student information",18,Ui.INK,true));Ui.gap(card,20);
        card.addView(Ui.text(this,"Full name",13,Ui.MUTED,false));
        card.addView(Ui.text(this,name,22,Ui.NAVY,true));Ui.gap(card,18);
        card.addView(Ui.text(this,"Registration number",13,Ui.MUTED,false));
        card.addView(Ui.text(this,reg,20,Ui.BLUE,true));
        page.addView(card);Ui.gap(page,14);
        page.addView(Ui.action(this,"Back to campus portal",R.drawable.ic_back,true,this::finish));
        root.addView(Ui.scroll(this,page),new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
    }
}
