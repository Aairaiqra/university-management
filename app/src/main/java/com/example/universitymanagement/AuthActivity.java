package com.example.universitymanagement;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.database.sqlite.SQLiteException;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** The local account screen supports registration and sign in without a server. */
public class AuthActivity extends Activity {
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private boolean signup=false,busy=false;
    private EditText nameField,registrationField,emailField,passwordField,confirmField;
    private TextView status;
    private LinearLayout submit;
    private final String universityUrl="https://www.superior.edu.pk/";

    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        SessionStore session=new SessionStore(this);
        if(session.accountId()>0){
            UniversityDBHelper db=new UniversityDBHelper(this);
            boolean exists=false;
            try{exists=db.getAccount(session.accountId())!=null;}catch(SQLiteException ignored){}finally{db.close();}
            if(exists){openPortal();return;}
            session.signOut();
        }
        signup=state!=null&&state.getBoolean("signup",false);
        showScreen(state==null?"":state.getString("email",""),
                state==null?"Iqra Asghar":state.getString("name","Iqra Asghar"),
                state==null?"":state.getString("registration",""));
    }
    private void showScreen(String email,String name,String registration){
        LinearLayout page=Ui.page(this);page.setFocusableInTouchMode(true);
        LinearLayout brand=Ui.row(this);brand.addView(Ui.iconTile(this,R.drawable.ic_campus,Ui.WHITE,Ui.BLUE));
        LinearLayout brandText=Ui.col(this);Ui.pad(brandText,11,0,0,0);
        brandText.addView(Ui.text(this,"University Management",Ui.compact(this)?17:19,Ui.NAVY,true));
        brandText.addView(Ui.text(this,"Student campus portal",13,Ui.MUTED,false));
        brand.addView(brandText,new LinearLayout.LayoutParams(0,-2,1));page.addView(brand);
        Ui.gap(page,12);
        page.addView(Ui.authArt(this,signup?R.drawable.art_account:R.drawable.art_campus));
        Ui.gap(page,15);
        page.addView(Ui.text(this,signup?"Create your account":"Welcome back",Ui.compact(this)?25:29,Ui.NAVY,true));
        Ui.gap(page,3);
        page.addView(Ui.text(this,signup?"Register to manage your student information.":"Sign in to continue to your campus dashboard.",14,Ui.MUTED,false));
        Ui.gap(page,13);
        LinearLayout form=Ui.card(this);
        if(signup){
            nameField=input(form,"Full name","Enter your name",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_WORDS,R.drawable.ic_user,false);
            nameField.setText(name);
            registrationField=input(form,"Registration number","Enter your registration number",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS,R.drawable.ic_id,false);
            registrationField.setText(registration);
        }else{nameField=null;registrationField=null;}
        emailField=input(form,"Email address","you@example.com",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,R.drawable.ic_mail,false);
        emailField.setText(email);
        passwordField=input(form,"Password",signup?"At least 8 characters":"Enter your password",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD,R.drawable.ic_lock,true);
        if(signup){
            confirmField=input(form,"Confirm password","Re-enter password",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD,R.drawable.ic_lock,true);
        }else confirmField=null;
        status=Ui.text(this,"",13,Ui.MUTED,false);
        status.setVisibility(android.view.View.GONE);status.setAccessibilityLiveRegion(android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE);
        form.addView(status);Ui.gap(form,4);
        submit=Ui.action(this,signup?"Create account":"Sign in",R.drawable.ic_arrow,true,this::submitForm);
        form.addView(submit);
        page.addView(form);Ui.gap(page,9);
        page.addView(Ui.action(this,signup?"Already registered? Sign in":"New student? Create an account",R.drawable.ic_user,false,this::switchMode));
        Ui.gap(page,12);
        TextView note=Ui.text(this,"This is a local app account. Use a separate password from your university login.",12,Ui.MUTED,false);
        note.setGravity(Gravity.CENTER);page.addView(note);Ui.gap(page,5);
        page.addView(Ui.action(this,"Visit Superior University",R.drawable.ic_globe,false,this::openUniversityWebsite));
        setContentView(Ui.scroll(this,page));page.requestFocus();Ui.reveal(form);
    }
    private EditText input(LinearLayout parent,String label,String hint,int type,int icon,boolean password){
        LinearLayout heading=Ui.row(this);heading.addView(Ui.icon(this,icon,Ui.BLUE,18));
        TextView title=Ui.text(this,label,14,Ui.INK,true);Ui.pad(title,7,0,0,0);
        heading.addView(title,new LinearLayout.LayoutParams(0,-2,1));parent.addView(heading);Ui.gap(parent,5);
        LinearLayout wrapper=Ui.row(this);wrapper.setBackground(Ui.shape(this,Ui.BG,13,Ui.LINE));
        EditText field=new EditText(this);field.setId(android.view.View.generateViewId());title.setLabelFor(field.getId());
        field.setInputType(type);field.setSingleLine(true);field.setTextSize(15);field.setTypeface(android.graphics.Typeface.DEFAULT);
        field.setTextColor(Ui.INK);field.setHintTextColor(Ui.MUTED);field.setHint(hint);
        field.setBackgroundColor(Color.TRANSPARENT);Ui.pad(field,12,10,8,10);field.setMinimumHeight(Ui.dp(this,50));
        wrapper.addView(field,new LinearLayout.LayoutParams(0,-2,1));
        if(password){
            field.setTransformationMethod(PasswordTransformationMethod.getInstance());
            field.setSaveEnabled(false);
            TextView toggle=Ui.text(this,"Show",13,Ui.BLUE,true);Ui.pad(toggle,9,8,10,8);
            toggle.setGravity(Gravity.CENTER);toggle.setMinimumHeight(Ui.dp(this,48));toggle.setContentDescription("Show password");
            toggle.setOnClickListener(v->{
                boolean hidden=field.getTransformationMethod() instanceof PasswordTransformationMethod;
                field.setTransformationMethod(hidden?HideReturnsTransformationMethod.getInstance():PasswordTransformationMethod.getInstance());
                field.setTypeface(android.graphics.Typeface.DEFAULT);
                toggle.setText(hidden?"Hide":"Show");toggle.setContentDescription(hidden?"Hide password":"Show password");
                field.setSelection(field.length());
            });
            wrapper.addView(toggle,Ui.lp(-2,-2));
        }
        parent.addView(wrapper,Ui.lp(-1,-2));Ui.gap(parent,12);return field;
    }
    private static String value(EditText field){return field==null?"":field.getText().toString().trim();}
    private static char[] password(EditText input){
        char[] chars=new char[input.length()];
        for(int i=0;i<chars.length;i++)chars[i]=input.getText().charAt(i);
        return chars;
    }
    private void switchMode(){
        if(busy)return;
        String email=value(emailField), name=nameField==null?"Iqra Asghar":value(nameField), registration=value(registrationField);
        signup=!signup;showScreen(email,name,registration);
    }
    private void submitForm(){
        if(busy)return;
        final boolean creating=signup;
        final String email=value(emailField),name=value(nameField),reg=value(registrationField);
        if(creating&&name.isEmpty()){nameField.setError("Enter your name");nameField.requestFocus();return;}
        if(creating&&reg.isEmpty()){registrationField.setError("Enter your registration number");registrationField.requestFocus();return;}
        if(creating&&name.length()>100){nameField.setError("Use 100 characters or fewer");return;}
        if(creating&&reg.length()>64){registrationField.setError("Use 64 characters or fewer");return;}
        if(!Patterns.EMAIL_ADDRESS.matcher(email).matches()){emailField.setError("Enter a valid email address");emailField.requestFocus();return;}
        char[] pass=password(passwordField);
        if(pass.length==0||(creating&&pass.length<8)){
            passwordField.setError(creating?"Use at least 8 characters":"Enter your password");
            passwordField.requestFocus();Arrays.fill(pass,'\0');return;
        }
        if(pass.length>256){passwordField.setError("Use 256 characters or fewer");Arrays.fill(pass,'\0');return;}
        if(creating){
            char[] confirmation=password(confirmField);boolean equal=Arrays.equals(pass,confirmation);
            Arrays.fill(confirmation,'\0');
            if(!equal){confirmField.setError("Passwords do not match");confirmField.requestFocus();Arrays.fill(pass,'\0');return;}
        }
        busy=true;submit.setEnabled(false);submit.setAlpha(0.65f);
        showStatus(creating?"Creating your account…":"Signing in…",false);
        worker.execute(()->{
            Account result=null;String failure=null;
            UniversityDBHelper db=new UniversityDBHelper(getApplicationContext());
            try{
                result=creating?db.createAccount(name,email,reg,pass):db.authenticate(email,pass);
                if(result==null)failure=creating?"Email or registration number is already registered.":"Email or password is incorrect.";
            }catch(SQLiteException|GeneralSecurityException e){failure="Unable to access the local account. Please try again.";}
            finally{Arrays.fill(pass,'\0');db.close();}
            Account account=result;String message=failure;
            runOnUiThread(()->{
                if(isFinishing()||isDestroyed())return;
                busy=false;submit.setEnabled(true);submit.setAlpha(1f);
                if(account!=null){new SessionStore(this).signIn(account.id);openPortal();}
                else showStatus(message!=null?message:"Unable to continue. Please try again.",true);
            });
        });
    }
    private void showStatus(String message,boolean error){
        status.setVisibility(android.view.View.VISIBLE);status.setText(message);status.setTextColor(error?0xFF9D3B45:Ui.BLUE);
    }
    private void openPortal(){
        Intent intent=new Intent(this,MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);finish();
    }
    private void openUniversityWebsite(){
        try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(universityUrl)));}
        catch(ActivityNotFoundException e){Toast.makeText(this,"No browser is installed on this device.",Toast.LENGTH_LONG).show();}
    }
    @Override protected void onSaveInstanceState(Bundle out){
        out.putBoolean("signup",signup);out.putString("email",value(emailField));
        out.putString("name",nameField==null?"Iqra Asghar":value(nameField));out.putString("registration",value(registrationField));
        super.onSaveInstanceState(out);
    }
    @Override public void onBackPressed(){
        if(busy)return;
        if(signup)switchMode();else super.onBackPressed();
    }
    @Override protected void onDestroy(){worker.shutdown();super.onDestroy();}
}
