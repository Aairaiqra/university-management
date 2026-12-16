package com.example.universitymanagement;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.view.animation.DecelerateInterpolator;
import android.animation.ValueAnimator;
import android.os.Build;

final class Ui {
    static final int NAVY=0xFF101F35, BLUE=0xFF294660, COBALT=0xFF294660,
            OCEAN=0xFF456279, SKY=0xFFE4EAEE, BG=0xFFF6F5F1, FIELD=0xFFF3F5F5, INK=0xFF172B3D,
            MUTED=0xFF46586A, LINE=0xFFCDD7DC, WHITE=Color.WHITE, TEALBLUE=0xFFE6ECEF;
    private Ui() {}
    static int dp(Context c,float n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
    static boolean compact(Context c){return c.getResources().getConfiguration().screenWidthDp<360;}
    static int side(Context c){
        int width=c.getResources().getConfiguration().screenWidthDp;
        return width<360?12:width<=640?18:Math.max(20,(width-640)/2);
    }
    static LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
    static LinearLayout col(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);return l;}
    static LinearLayout row(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    static void pad(View v,int left,int top,int right,int bottom){
        Context c=v.getContext();v.setPadding(dp(c,left),dp(c,top),dp(c,right),dp(c,bottom));
    }
    static GradientDrawable shape(Context c,int color,int radius,int stroke){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(c,radius));
        if(stroke!=0)d.setStroke(dp(c,1),stroke);return d;
    }
    static GradientDrawable gradient(Context c){
        return shape(c,NAVY,15,0);
    }
    static TextView text(Context c,String value,float size,int color,boolean bold){
        TextView t=new TextView(c);t.setText(value);t.setTextSize(size);t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        t.setIncludeFontPadding(true);return t;
    }
    static TextView section(Context c,String title){return text(c,title,compact(c)?18:20,INK,true);}
    static void gap(LinearLayout parent,int n){View v=new View(parent.getContext());parent.addView(v,lp(-1,dp(parent.getContext(),n)));}
    static View rule(Context c){View line=new View(c);line.setBackgroundColor(LINE);return line;}
    static ImageView icon(Context c,int res,int tint,int size){
        ImageView v=new ImageView(c);v.setImageResource(res);v.setColorFilter(tint);
        v.setLayoutParams(lp(dp(c,size),dp(c,size)));v.setScaleType(ImageView.ScaleType.FIT_CENTER);
        v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);return v;
    }
    static ImageView iconTile(Context c,int res){return iconTile(c,res,BLUE,SKY);}
    static ImageView iconTile(Context c,int res,int tint,int background){
        ImageView v=icon(c,res,tint,compact(c)?40:44);
        v.setBackground(shape(c,background,9,0));pad(v,9,9,9,9);return v;
    }
    static void clickable(View v,int color,int stroke,int radius,Runnable action){
        Context c=v.getContext();
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33456079),shape(c,color,radius,stroke),null));
        v.setClickable(true);v.setFocusable(true);v.setOnClickListener(view->action.run());
    }
    static LinearLayout card(Context c){
        LinearLayout card=col(c);card.setBackground(shape(c,WHITE,12,LINE));
        int p=compact(c)?12:16;pad(card,p,p,p,p);return card;
    }
    static LinearLayout action(Context c,String label,int res,boolean primary,Runnable run){
        LinearLayout item=row(c);item.setGravity(Gravity.CENTER);pad(item,10,9,10,9);
        item.setMinimumHeight(dp(c,50));int color=primary?WHITE:BLUE;
        if(res!=0)item.addView(icon(c,res,color,18));
        TextView title=text(c,label,15,color,true);
        if(res!=0)pad(title,6,0,0,0);
        title.setGravity(Gravity.CENTER);
        item.addView(title,new LinearLayout.LayoutParams(-2,-2,0));
        clickable(item,primary?NAVY:SKY,primary?0:LINE,9,run);
        item.setContentDescription(label);return item;
    }
    static void toolBar(LinearLayout root,String title,Runnable back){
        Context c=root.getContext();int p=compact(c)?12:16;
        LinearLayout bar=row(c);pad(bar,p,7,p,7);bar.setBackgroundColor(WHITE);
        ImageView arrow=icon(c,R.drawable.ic_back,BLUE,44);pad(arrow,11,11,11,11);
        arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);arrow.setContentDescription("Go back");
        clickable(arrow,SKY,0,9,back);bar.addView(arrow);
        TextView t=text(c,title,compact(c)?18:20,INK,true);pad(t,12,0,0,0);
        bar.addView(t,new LinearLayout.LayoutParams(0,-2,1));root.addView(bar,lp(-1,-2));
        root.addView(rule(c),lp(-1,dp(c,1)));
    }
    static ScrollView scroll(Context c,LinearLayout content){
        ScrollView sc=new ScrollView(c);sc.setFillViewport(true);sc.setClipToPadding(false);
        sc.setVerticalScrollBarEnabled(true);sc.addView(content,new ScrollView.LayoutParams(-1,-2));return sc;
    }
    static LinearLayout page(Context c){
        LinearLayout p=col(c);p.setBackgroundColor(BG);int s=side(c);
        pad(p,s,12,s,18);return p;
    }
    static FrameLayout hero(Context c,String headline,String sub,int minHeight){
        return hero(c,headline,sub,minHeight,R.drawable.art_campus);
    }
    static FrameLayout hero(Context c,String headline,String sub,int minHeight,int artRes){
        FrameLayout hero=new FrameLayout(c);
        hero.setBackground(shape(c,NAVY,15,0));hero.setClipToOutline(true);
        hero.setLayoutParams(lp(-1,-2));
        int height=Math.max(minHeight,compact(c)?138:148);
        hero.setMinimumHeight(dp(c,height));
        boolean stacked=c.getResources().getConfiguration().fontScale>1.24f;
        LinearLayout content=stacked?col(c):row(c);
        content.setGravity(Gravity.CENTER_VERTICAL);pad(content,16,14,12,14);
        content.setMinimumHeight(dp(c,height));
        LinearLayout textArea=col(c);textArea.setGravity(Gravity.CENTER_VERTICAL);
        TextView title=text(c,headline,compact(c)?23:27,0xFFF6F5F1,true);
        title.setTypeface(Typeface.create("serif",Typeface.BOLD));title.setLineSpacing(dp(c,1),1);
        textArea.addView(title,lp(-1,-2));gap(textArea,7);
        TextView description=text(c,sub,14,0xFFDFE7ED,false);
        textArea.addView(description,lp(-1,-2));
        int viewport=c.getResources().getConfiguration().screenWidthDp;
        int artWidth=compact(c)?110:viewport<=440?132:158;
        int artHeight=compact(c)?110:126;
        FrameLayout artPanel=new FrameLayout(c);
        ImageView grid=new ImageView(c);grid.setImageResource(R.drawable.bg_orbit);grid.setScaleType(ImageView.ScaleType.FIT_XY);
        grid.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        artPanel.addView(grid,new FrameLayout.LayoutParams(-1,-1));
        ImageView picture=new ImageView(c);picture.setImageResource(artRes);picture.setScaleType(ImageView.ScaleType.FIT_CENTER);
        picture.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        artPanel.addView(picture,new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER));
        if(stacked){
            content.addView(textArea,lp(-1,-2));gap(content,10);
            content.addView(artPanel,lp(-1,dp(c,artHeight)));
        }else{
            content.addView(textArea,new LinearLayout.LayoutParams(0,-2,1));
            LinearLayout.LayoutParams visual=new LinearLayout.LayoutParams(dp(c,artWidth),dp(c,artHeight));
            visual.leftMargin=dp(c,8);content.addView(artPanel,visual);
        }
        hero.addView(content,new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER_VERTICAL));return hero;
    }
    static LinearLayout dashboardCard(Context c,int ico,String title,String subtitle,Runnable run){
        LinearLayout card=col(c);pad(card,13,13,13,13);
        clickable(card,WHITE,LINE,12,run);card.setContentDescription(title+", "+subtitle);
        LinearLayout heading=row(c);
        heading.addView(iconTile(c,ico,NAVY,SKY));
        View space=new View(c);heading.addView(space,new LinearLayout.LayoutParams(0,1,1));
        heading.addView(icon(c,R.drawable.ic_arrow,BLUE,18));card.addView(heading,lp(-1,-2));
        gap(card,12);card.addView(text(c,title,16,INK,true),lp(-1,-2));
        gap(card,4);card.addView(text(c,subtitle,13,MUTED,false),lp(-1,-2));
        card.setMinimumHeight(dp(c,146));return card;
    }
    static LinearLayout shortcut(Context c,int ico,String title,String subtitle,Runnable action){
        return shortcut(c,ico,title,subtitle,WHITE,BLUE,SKY,action);
    }
    static LinearLayout shortcut(Context c,int ico,String title,String subtitle,int background,int tint,int tileColor,Runnable action){
        LinearLayout line=row(c);pad(line,12,13,12,13);line.setMinimumHeight(dp(c,70));
        clickable(line,background,LINE,10,action);line.setContentDescription(title+", "+subtitle);
        line.addView(iconTile(c,ico,tint,tileColor));
        LinearLayout descriptions=col(c);pad(descriptions,11,0,5,0);
        descriptions.addView(text(c,title,16,INK,true));gap(descriptions,3);
        descriptions.addView(text(c,subtitle,13,MUTED,false));
        line.addView(descriptions,new LinearLayout.LayoutParams(0,-2,1));line.addView(icon(c,R.drawable.ic_chevron,BLUE,18));
        return line;
    }
    static void addWeighted(LinearLayout parent,View child,int marginRight){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);
        p.rightMargin=dp(parent.getContext(),marginRight);
        if(child instanceof LinearLayout){
            LinearLayout row=(LinearLayout)child;
            if(row.getOrientation()==LinearLayout.HORIZONTAL&&row.getChildCount()>0){
                View label=row.getChildAt(row.getChildCount()-1);
                if(label instanceof TextView)label.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
            }
        }
        parent.addView(child,p);
    }
    static boolean animationsEnabled(){
        return Build.VERSION.SDK_INT<26||ValueAnimator.areAnimatorsEnabled();
    }
    static void reveal(View view){
        if(!animationsEnabled())return;
        view.animate().cancel();view.setAlpha(0.92f);view.setTranslationY(dp(view.getContext(),4));
        view.animate().alpha(1f).translationY(0).setDuration(220)
                .setInterpolator(new DecelerateInterpolator()).start();
    }
    static LinearLayout bottomNav(Activity activity,String selected){
        LinearLayout wrap=col(activity);wrap.setBackgroundColor(BG);
        int horizontal=compact(activity)?7:Math.max(10,side(activity));
        pad(wrap,horizontal,4,horizontal,6);
        LinearLayout bar=row(activity);pad(bar,5,5,5,5);
        bar.setBackground(shape(activity,NAVY,13,0));bar.setElevation(dp(activity,2));
        String[] labels={"Home","Courses","Records","Profile"};
        String[] keys={Navigation.HOME,Navigation.COURSES,Navigation.RECORDS,Navigation.PROFILE};
        int[] icons={R.drawable.ic_home,R.drawable.ic_book,R.drawable.ic_people,R.drawable.ic_user};
        for(int i=0;i<labels.length;i++){
            String key=keys[i],label=labels[i];boolean active=selected.equals(key);
            LinearLayout item=col(activity);item.setGravity(Gravity.CENTER);pad(item,2,6,2,6);
            item.setMinimumHeight(dp(activity,62));
            item.addView(icon(activity,icons[i],active?NAVY:0xFFF6F5F1,23));
            gap(item,4);TextView caption=text(activity,label,12,active?NAVY:0xFFF6F5F1,true);
            caption.setGravity(Gravity.CENTER);item.addView(caption,lp(-1,-2));
            clickable(item,active?0xFFF6F5F1:0xFF000000,0,9,()->Navigation.go(activity,key));
            if(!active)item.setBackground(new RippleDrawable(ColorStateList.valueOf(0x3369879D),shape(activity,0x00000000,9,0),shape(activity,WHITE,9,0)));
            item.setSelected(active);item.setContentDescription(label+(active?", selected":""));
            LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(0,-2,1);
            params.setMargins(dp(activity,2),0,dp(activity,2),0);bar.addView(item,params);
        }
        wrap.addView(bar,lp(-1,-2));return wrap;
    }
}
