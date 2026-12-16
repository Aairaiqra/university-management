package com.example.universitymanagement;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

/** Hosts two AndroidX fragments and demonstrates explicit / implicit Intents. */
public class MainActivity extends FragmentActivity {
    public static final String EXTRA_NAME="student_name";
    public static final String EXTRA_REGISTRATION="registration_number";
    private static final String HOME="home";
    private static final String PROFILE="profile";
    private String selected=HOME;
    private LinearLayout homeNav,profileNav;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root=Ui.col(this);root.setBackgroundColor(Ui.BG);
        LinearLayout top=Ui.row(this);Ui.pad(top,20,13,20,12);top.setBackgroundColor(Ui.WHITE);
        top.addView(Ui.iconTile(this,R.drawable.ic_campus));
        LinearLayout label=Ui.col(this);Ui.pad(label,11,0,0,0);
        label.addView(Ui.text(this,"University Management",19,Ui.NAVY,true));
        label.addView(Ui.text(this,"Your campus portal",12,Ui.MUTED,false));
        top.addView(label,new LinearLayout.LayoutParams(0,-2,1));
        root.addView(top,Ui.lp(-1,-2));

        FrameLayout container=new FrameLayout(this);
        container.setId(R.id.fragment_container);
        root.addView(container,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout bottom=Ui.row(this);Ui.pad(bottom,14,8,14,8);
        bottom.setBackgroundColor(Ui.WHITE);
        homeNav=Ui.col(this);profileNav=Ui.col(this);
        bottom.addView(homeNav,new LinearLayout.LayoutParams(0,-2,1));
        bottom.addView(profileNav,new LinearLayout.LayoutParams(0,-2,1));
        root.addView(bottom,Ui.lp(-1,-2));
        setContentView(root);
        if(savedInstanceState==null) showFragment(HOME);
        else {
            selected=savedInstanceState.getString("tab",HOME);
            updateNav();
        }
    }
    void showFragment(String tab) {
        selected=tab;
        Fragment fragment=PROFILE.equals(tab)?new ProfileFragment():new HomeFragment();
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container,fragment,tab).commit();
        updateNav();
    }
    private void updateNav() {
        buildNav(homeNav,"Home",R.drawable.ic_home,HOME);
        buildNav(profileNav,"Profile",R.drawable.ic_user,PROFILE);
    }
    private void buildNav(LinearLayout item,String title,int icon,String tag) {
        item.removeAllViews();
        boolean active=selected.equals(tag);
        item.setGravity(Gravity.CENTER);Ui.pad(item,8,7,8,7);
        ImageView image=Ui.icon(this,icon,active?Ui.BLUE:Ui.MUTED,23);
        item.addView(image);Ui.gap(item,2);
        TextView t=Ui.text(this,title,12,active?Ui.BLUE:Ui.MUTED,active);item.addView(t);
        Ui.clickable(item,active?Ui.SKY:Ui.WHITE,0,15,()->{
            if(!selected.equals(tag))showFragment(tag);
        });
        item.setContentDescription(title+(active?", selected":""));
        item.setSelected(active);
    }
    @Override protected void onSaveInstanceState(Bundle out){
        out.putString("tab",selected);super.onSaveInstanceState(out);
    }
    // A1 and A2: explicit Activity intent plus two extras.
    public void openProfileActivity() {
        ProfileStore profile=new ProfileStore(this);
        Intent intent=new Intent(MainActivity.this,ProfileActivity.class);
        intent.putExtra(EXTRA_NAME,profile.name());
        intent.putExtra(EXTRA_REGISTRATION,profile.registration());
        startActivity(intent);
    }
    public void openCourses(){startActivity(new Intent(this,CoursesActivity.class));}
    public void openRecords(){startActivity(new Intent(this,StudentRecordsActivity.class));}

    // A3: implicit intent delegates opening a URL to an installed browser.
    public void openWebsite() {
        Intent intent=new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.superior.edu.pk/"));
        try { startActivity(intent); }
        catch (ActivityNotFoundException e) {
            Toast.makeText(this,"No browser is installed on this device.",Toast.LENGTH_LONG).show();
        }
    }
}
