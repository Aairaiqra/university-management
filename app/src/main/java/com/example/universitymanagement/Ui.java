package com.example.universitymanagement;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Small reusable native-view helpers keep the screens clean and consistent. */
final class Ui {
    static final int NAVY = Color.rgb(16,44,81);
    static final int BLUE = Color.rgb(23,105,209);
    static final int SKY = Color.rgb(230,240,255);
    static final int BG = Color.rgb(245,248,254);
    static final int INK = Color.rgb(22,47,77);
    static final int MUTED = Color.rgb(85,109,139);
    static final int LINE = Color.rgb(219,230,245);
    static final int WHITE = Color.WHITE;

    private Ui() {}
    static int dp(Context c, float n) {
        return Math.round(n * c.getResources().getDisplayMetrics().density);
    }
    static LinearLayout.LayoutParams lp(int w,int h) { return new LinearLayout.LayoutParams(w,h); }
    static LinearLayout col(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }
    static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }
    static void pad(View v, int left,int top,int right,int bottom) {
        Context c=v.getContext();
        v.setPadding(dp(c,left),dp(c,top),dp(c,right),dp(c,bottom));
    }
    static GradientDrawable shape(Context c,int color,int radius,int stroke) {
        GradientDrawable d=new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(c,radius));
        if(stroke!=0)d.setStroke(dp(c,1),stroke);
        return d;
    }
    static GradientDrawable gradient(Context c) {
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{NAVY,Color.rgb(25,77,144),Color.rgb(24,112,193)});
        d.setCornerRadius(dp(c,24));
        return d;
    }
    static TextView text(Context c,String value,float size,int color,boolean bold) {
        TextView t=new TextView(c);
        t.setText(value);t.setTextSize(size);t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        t.setIncludeFontPadding(true);
        return t;
    }
    static TextView section(Context c,String s) { return text(c,s,20,INK,true); }
    static void gap(LinearLayout parent,int n) {
        View v=new View(parent.getContext());
        parent.addView(v,lp(-1,dp(parent.getContext(),n)));
    }
    static ImageView icon(Context c,int res,int tint,int size) {
        ImageView v=new ImageView(c);
        v.setImageResource(res);v.setColorFilter(tint);
        v.setLayoutParams(lp(dp(c,size),dp(c,size)));
        v.setScaleType(ImageView.ScaleType.FIT_CENTER);
        v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return v;
    }
    static ImageView iconTile(Context c,int res) {
        ImageView v=icon(c,res,BLUE,46);
        v.setBackground(shape(c,SKY,14,0));pad(v,11,11,11,11);
        return v;
    }
    static void clickable(View v,int color,int stroke,int radius,Runnable action) {
        Context c=v.getContext();
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x332A78D8),
                shape(c,color,radius,stroke),null));
        v.setClickable(true);v.setFocusable(true);v.setOnClickListener(view->action.run());
    }
    static LinearLayout card(Context c) {
        LinearLayout card=col(c);card.setBackground(shape(c,WHITE,18,LINE));pad(card,16,16,16,16);
        return card;
    }
    static LinearLayout action(Context c,String label,int res,boolean primary,Runnable run) {
        LinearLayout item=row(c);item.setGravity(Gravity.CENTER);pad(item,9,10,9,10);
        item.setMinimumHeight(dp(c,48));
        int color=primary?WHITE:BLUE;
        if(res!=0) {
            ImageView icon=icon(c,res,color,18);item.addView(icon);
        }
        TextView title=text(c,label,14,color,true);
        if(res!=0)title.setPadding(dp(c,6),0,0,0);
        item.addView(title);
        clickable(item,primary?BLUE:SKY,0,12,run);
        item.setContentDescription(label);
        return item;
    }
    static void toolBar(LinearLayout root,String title,Runnable back) {
        Context c=root.getContext();
        LinearLayout bar=row(c);pad(bar,16,10,18,10);bar.setBackgroundColor(WHITE);
        ImageView arrow=icon(c,R.drawable.ic_back,BLUE,44);pad(arrow,11,11,11,11);
        arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        arrow.setContentDescription("Go back");clickable(arrow,SKY,0,14,back);
        bar.addView(arrow);
        TextView t=text(c,title,20,INK,true);pad(t,14,0,0,0);
        bar.addView(t,new LinearLayout.LayoutParams(0,-2,1));
        root.addView(bar,lp(-1,-2));
    }
    static ScrollView scroll(Context c,LinearLayout content) {
        ScrollView sc=new ScrollView(c);
        sc.setFillViewport(true);sc.setClipToPadding(false);
        sc.setVerticalScrollBarEnabled(false);
        sc.addView(content,new ScrollView.LayoutParams(-1,-2));
        return sc;
    }
    static LinearLayout page(Context c) {
        LinearLayout p=col(c);p.setBackgroundColor(BG);pad(p,20,18,20,24);
        return p;
    }
    static FrameLayout hero(Context c, String headline, String sub, int height) {
        FrameLayout hero=new FrameLayout(c);hero.setBackground(gradient(c));hero.setClipToOutline(true);
        hero.setLayoutParams(lp(-1,dp(c,height)));
        ImageView illustration=new ImageView(c);
        illustration.setImageResource(R.drawable.bg_orbit);
        illustration.setScaleType(ImageView.ScaleType.FIT_XY);
        illustration.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        hero.addView(illustration,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout textArea=col(c);
        textArea.setGravity(Gravity.CENTER_VERTICAL);
        pad(textArea,20,14,100,14);
        TextView title=text(c,headline,25,WHITE,true);
        title.setLineSpacing(dp(c,2),1);
        textArea.addView(title);
        gap(textArea,7);
        textArea.addView(text(c,sub,14,0xFFDAEBFF,false));
        hero.addView(textArea,new FrameLayout.LayoutParams(-1,-1));
        return hero;
    }
    static LinearLayout shortcut(Context c,int ico,String title,String subtitle,Runnable action) {
        LinearLayout line=row(c);pad(line,13,14,13,14);
        clickable(line,WHITE,LINE,16,action);
        line.setContentDescription(title+", "+subtitle);
        line.addView(iconTile(c,ico));
        LinearLayout descriptions=col(c);pad(descriptions,12,0,7,0);
        descriptions.addView(text(c,title,16,INK,true));gap(descriptions,3);
        descriptions.addView(text(c,subtitle,13,MUTED,false));
        line.addView(descriptions,new LinearLayout.LayoutParams(0,-2,1));
        line.addView(icon(c,R.drawable.ic_chevron,MUTED,18));
        return line;
    }
    static void addWeighted(LinearLayout parent,View child, int marginRight) {
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);
        p.rightMargin=dp(parent.getContext(),marginRight);
        parent.addView(child,p);
    }
}
