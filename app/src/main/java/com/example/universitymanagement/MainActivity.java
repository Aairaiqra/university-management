package com.example.universitymanagement;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

/** Hosts the Home and Profile fragments, plus explicit and implicit activity navigation. */
public class MainActivity extends FragmentActivity {
    public static final String EXTRA_NAME="student_name", EXTRA_REGISTRATION="registration_number";
    private String selected=Navigation.HOME;
    private LinearLayout navHost;

    @Override protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        if(!SessionStore.require(this))return;
        LinearLayout root=Ui.col(this);root.setBackgroundColor(Ui.BG);
        LinearLayout top=Ui.row(this);int p=Ui.compact(this)?12:18;
        Ui.pad(top,p,9,p,9);top.setBackgroundColor(Ui.WHITE);
        top.addView(Ui.iconTile(this,R.drawable.ic_campus,Ui.WHITE,Ui.BLUE));
        LinearLayout label=Ui.col(this);Ui.pad(label,10,0,0,0);
        label.addView(Ui.text(this,"University Management",Ui.compact(this)?17:19,Ui.NAVY,true));
        label.addView(Ui.text(this,"Student campus portal",12,Ui.MUTED,false));
        top.addView(label,new LinearLayout.LayoutParams(0,-2,1));root.addView(top,Ui.lp(-1,-2));
        root.addView(Ui.rule(this),Ui.lp(-1,Ui.dp(this,1)));
        FrameLayout container=new FrameLayout(this);container.setId(R.id.fragment_container);
        root.addView(container,new LinearLayout.LayoutParams(-1,0,1));
        navHost=Ui.col(this);root.addView(navHost,Ui.lp(-1,-2));setContentView(root);
        if(savedInstanceState==null){
            String destination=getIntent().getStringExtra(Navigation.EXTRA_DESTINATION);
            showFragment(Navigation.PROFILE.equals(destination)?Navigation.PROFILE:Navigation.HOME);
            if(Navigation.COURSES.equals(destination)||Navigation.RECORDS.equals(destination))navigate(destination);
        }else{
            selected=savedInstanceState.getString("tab",Navigation.HOME);updateNav();
        }
    }
    @Override protected void onNewIntent(Intent intent){
        super.onNewIntent(intent);setIntent(intent);
        String destination=intent.getStringExtra(Navigation.EXTRA_DESTINATION);
        if(destination!=null)navigate(destination);
    }
    void navigate(String destination){
        if(Navigation.COURSES.equals(destination)){openCourses();return;}
        if(Navigation.RECORDS.equals(destination)){openRecords();return;}
        if(!selected.equals(destination))showFragment(destination);
    }
    void showFragment(String tab){
        selected=tab;
        Fragment fragment=Navigation.PROFILE.equals(tab)?new ProfileFragment():new HomeFragment();
        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,fragment,tab).commit();
        updateNav();
        android.view.View container=findViewById(R.id.fragment_container);
        if(container!=null)Ui.reveal(container);
    }
    private void updateNav(){navHost.removeAllViews();navHost.addView(Ui.bottomNav(this,selected));}
    @Override protected void onSaveInstanceState(Bundle out){out.putString("tab",selected);super.onSaveInstanceState(out);}
    @Override public void onBackPressed(){
        if(Navigation.PROFILE.equals(selected))showFragment(Navigation.HOME);else super.onBackPressed();
    }
    // Explicit Intent sends student data to ProfileActivity.
    public void openProfileActivity(){
        ProfileStore profile=new ProfileStore(this);
        Intent intent=new Intent(MainActivity.this,ProfileActivity.class);
        intent.putExtra(EXTRA_NAME,profile.name());intent.putExtra(EXTRA_REGISTRATION,profile.registration());
        startActivity(intent);
    }
    public void openCourses(){startActivity(new Intent(this,CoursesActivity.class));}
    public void openRecords(){startActivity(new Intent(this,StudentRecordsActivity.class));}
    // Implicit Intent asks the installed browser to open the university website.
    public void openWebsite(){
        Intent intent=new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.superior.edu.pk/"));
        try{startActivity(intent);}
        catch(ActivityNotFoundException e){Toast.makeText(this,"No browser is installed on this device.",Toast.LENGTH_LONG).show();}
    }
}
