package com.example.universitymanagement;

import android.app.Activity;
import android.os.Bundle;
import android.widget.LinearLayout;

/** Displays the student name and registration number received through an explicit Intent. */
public class ProfileActivity extends Activity {
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        if(!SessionStore.require(this))return;
        String name=getIntent().getStringExtra(MainActivity.EXTRA_NAME);
        String reg=getIntent().getStringExtra(MainActivity.EXTRA_REGISTRATION);
        if(name==null)name="Student";if(reg==null)reg="Not provided";
        LinearLayout root=Ui.col(this);root.setBackgroundColor(Ui.BG);Ui.toolBar(root,"Student profile",this::finish);
        LinearLayout page=Ui.page(this);
        page.addView(Ui.hero(this,"Student identity","Your university profile details.",120,R.drawable.art_account));Ui.gap(page,13);
        LinearLayout card=Ui.card(this);
        card.addView(Ui.iconTile(this,R.drawable.ic_id,Ui.WHITE,Ui.BLUE));Ui.gap(card,10);
        card.addView(Ui.text(this,"Full name",13,Ui.MUTED,false));card.addView(Ui.text(this,name,22,Ui.NAVY,true));
        Ui.gap(card,14);card.addView(Ui.rule(this),Ui.lp(-1,Ui.dp(this,1)));Ui.gap(card,14);
        card.addView(Ui.text(this,"Registration number",13,Ui.MUTED,false));
        card.addView(Ui.text(this,reg,20,Ui.BLUE,true));
        page.addView(card);Ui.gap(page,12);
        page.addView(Ui.action(this,"Back to previous screen",R.drawable.ic_back,true,this::finish));
        root.addView(Ui.scroll(this,page),new LinearLayout.LayoutParams(-1,0,1));
        root.addView(Ui.bottomNav(this,Navigation.PROFILE));setContentView(root);
    }
}
