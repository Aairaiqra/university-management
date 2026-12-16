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
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.os.Build;

/** Reusable native-view helpers. Content is measured in dp/sp and allowed to wrap. */
final class Ui {
    static final int NAVY=0xFF102E58, BLUE=0xFF205DCF, COBALT=0xFF1745AA,
            OCEAN=0xFF227DC8, SKY=0xFFE5EFFF, BG=0xFFF1F6FE, INK=0xFF183757,
            MUTED=0xFF526B8A, LINE=0xFFD0DFF4, WHITE=Color.WHITE, TEALBLUE=0xFFDCEFFF;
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
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{NAVY,COBALT,0xFF287DC9});
        d.setCornerRadius(dp(c,22));return d;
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
        ImageView v=icon(c,res,tint,compact(c)?42:46);
        v.setBackground(shape(c,background,13,0));pad(v,10,10,10,10);return v;
    }
    static void clickable(View v,int color,int stroke,int radius,Runnable action){
        Context c=v.getContext();
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x332A78D8),shape(c,color,radius,stroke),null));
        v.setClickable(true);v.setFocusable(true);v.setOnClickListener(view->action.run());
    }
    static LinearLayout card(Context c){
        LinearLayout card=col(c);card.setBackground(shape(c,WHITE,18,LINE));
        int p=compact(c)?12:16;pad(card,p,p,p,p);return card;
    }
    static LinearLayout action(Context c,String label,int res,boolean primary,Runnable run){
        LinearLayout item=row(c);item.setGravity(Gravity.CENTER);pad(item,8,9,8,9);
        item.setMinimumHeight(dp(c,50));int color=primary?WHITE:BLUE;
        if(res!=0)item.addView(icon(c,res,color,18));
        TextView title=text(c,label,15,color,true);
        if(res!=0)pad(title,6,0,0,0);
        title.setGravity(Gravity.CENTER);
        // The caption can wrap when a button is measured in a narrow row.
        item.addView(title,new LinearLayout.LayoutParams(-2,-2,0));
        clickable(item,primary?BLUE:SKY,0,12,run);
        item.setContentDescription(label);return item;
    }
    static void toolBar(LinearLayout root,String title,Runnable back){
        Context c=root.getContext();int p=compact(c)?12:16;
        LinearLayout bar=row(c);pad(bar,p,7,p,7);bar.setBackgroundColor(WHITE);
        ImageView arrow=icon(c,R.drawable.ic_back,BLUE,44);pad(arrow,11,11,11,11);
        arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);arrow.setContentDescription("Go back");
        clickable(arrow,SKY,0,13,back);bar.addView(arrow);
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
        // Draw the orbital decoration behind the content without letting its intrinsic size
        // determine the card height. This keeps banners compact on short phone screens.
        android.graphics.drawable.Drawable orbit=c.getDrawable(R.drawable.bg_orbit);
        FrameLayout hero=new FrameLayout(c){
            @Override protected void onDraw(android.graphics.Canvas canvas){
                super.onDraw(canvas);
                if(orbit!=null){orbit.setBounds(0,0,getWidth(),getHeight());orbit.draw(canvas);}
            }
        };
        hero.setWillNotDraw(false);hero.setBackground(gradient(c));hero.setClipToOutline(true);
        hero.setMinimumHeight(dp(c,minHeight));hero.setLayoutParams(lp(-1,-2));
        ImageView picture=new ImageView(c);picture.setImageResource(artRes);
        picture.setScaleType(ImageView.ScaleType.FIT_CENTER);picture.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int artWidth=compact(c)?92:118;
        FrameLayout.LayoutParams artPosition=new FrameLayout.LayoutParams(dp(c,artWidth),dp(c,105),Gravity.END|Gravity.CENTER_VERTICAL);
        artPosition.rightMargin=dp(c,4);hero.addView(picture,artPosition);
        LinearLayout textArea=col(c);textArea.setGravity(Gravity.CENTER_VERTICAL);
        textArea.setMinimumHeight(dp(c,minHeight));
        // Keep the artwork to the right, but let the card grow for longer text and font scaling.
        int inset=compact(c)?96:122;
        pad(textArea,compact(c)?15:19,17,inset,17);
        TextView title=text(c,headline,compact(c)?22:25,WHITE,true);
        title.setLineSpacing(dp(c,1),1);textArea.addView(title);gap(textArea,7);
        textArea.addView(text(c,sub,14,0xFFE3F1FF,false));
        hero.addView(textArea,new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER_VERTICAL));return hero;
    }
    static LinearLayout shortcut(Context c,int ico,String title,String subtitle,Runnable action){
        return shortcut(c,ico,title,subtitle,WHITE,BLUE,SKY,action);
    }
    static LinearLayout shortcut(Context c,int ico,String title,String subtitle,int background,int tint,int tileColor,Runnable action){
        LinearLayout line=row(c);pad(line,12,13,12,13);line.setMinimumHeight(dp(c,82));
        clickable(line,background,LINE,17,action);line.setContentDescription(title+", "+subtitle);
        line.addView(iconTile(c,ico,tint,tileColor));
        LinearLayout descriptions=col(c);pad(descriptions,11,0,5,0);
        descriptions.addView(text(c,title,16,INK,true));gap(descriptions,3);
        descriptions.addView(text(c,subtitle,13,MUTED,false));
        line.addView(descriptions,new LinearLayout.LayoutParams(0,-2,1));line.addView(icon(c,R.drawable.ic_chevron,BLUE,18));
        return line;
    }
    static void addWeighted(LinearLayout parent,View child,int marginRight){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.rightMargin=dp(parent.getContext(),marginRight);parent.addView(child,p);
    }
    static boolean animationsEnabled(){
        return Build.VERSION.SDK_INT<26||ValueAnimator.areAnimatorsEnabled();
    }
    static void reveal(View view){
        if(!animationsEnabled())return;
        view.animate().cancel();view.setAlpha(0f);view.setTranslationY(dp(view.getContext(),7));
        view.animate().alpha(1f).translationY(0).setDuration(290)
                .setInterpolator(new DecelerateInterpolator()).start();
    }
    static FrameLayout authArt(Context c,int imageRes){
        FrameLayout frame=new FrameLayout(c);
        frame.setBackground(gradient(c));frame.setClipToOutline(true);
        int height=compact(c)?115:138;
        frame.setLayoutParams(lp(-1,dp(c,height)));
        ImageView orbit=new ImageView(c);orbit.setImageResource(R.drawable.bg_orbit);
        orbit.setScaleType(ImageView.ScaleType.FIT_XY);
        orbit.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        frame.addView(orbit,new FrameLayout.LayoutParams(-1,-1));
        ImageView art=new ImageView(c);art.setImageResource(imageRes);art.setScaleType(ImageView.ScaleType.FIT_CENTER);
        art.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER);
        p.setMargins(dp(c,9),dp(c,10),dp(c,9),dp(c,7));frame.addView(art,p);
        if(animationsEnabled()){
            ObjectAnimator floatArt=ObjectAnimator.ofFloat(art,View.TRANSLATION_Y,0,-dp(c,4),0);
            floatArt.setDuration(1800);floatArt.setRepeatCount(1);
            art.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
                public void onViewAttachedToWindow(View v){floatArt.start();}
                public void onViewDetachedFromWindow(View v){floatArt.cancel();}
            });
        }
        return frame;
    }
    static LinearLayout bottomNav(Activity activity,String selected){
        LinearLayout wrap=col(activity);wrap.setBackgroundColor(BG);
        int horizontal=compact(activity)?7:Math.max(10,side(activity));
        pad(wrap,horizontal,4,horizontal,6);
        LinearLayout bar=row(activity);pad(bar,5,5,5,5);
        GradientDrawable nav=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{NAVY,0xFF1B4A99});
        nav.setCornerRadius(dp(activity,23));bar.setBackground(nav);bar.setElevation(dp(activity,3));
        String[] labels={"Home","Courses","Records","Profile"};
        String[] keys={Navigation.HOME,Navigation.COURSES,Navigation.RECORDS,Navigation.PROFILE};
        int[] icons={R.drawable.ic_home,R.drawable.ic_book,R.drawable.ic_people,R.drawable.ic_user};
        for(int i=0;i<labels.length;i++){
            String key=keys[i],label=labels[i];boolean active=selected.equals(key);
            LinearLayout item=col(activity);item.setGravity(Gravity.CENTER);pad(item,2,6,2,6);
            item.setMinimumHeight(dp(activity,62));
            item.addView(icon(activity,icons[i],active?BLUE:0xFFE3EEFF,23));
            gap(item,4);TextView caption=text(activity,label,12,active?NAVY:0xFFE3EEFF,active);
            caption.setGravity(Gravity.CENTER);item.addView(caption,lp(-1,-2));
            clickable(item,active?0xFFE6F1FF:0xFF000000,0,16,()->Navigation.go(activity,key));
            // A transparent ripple background keeps the navy gradient visible on inactive tabs.
            if(!active)item.setBackground(new RippleDrawable(ColorStateList.valueOf(0x334A91FF),shape(activity,0x00000000,16,0),shape(activity,WHITE,16,0)));
            item.setSelected(active);item.setContentDescription(label+(active?", selected":""));
            LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(0,-2,1);
            params.setMargins(dp(activity,2),0,dp(activity,2),0);bar.addView(item,params);
        }
        wrap.addView(bar,lp(-1,-2));return wrap;
    }
}
