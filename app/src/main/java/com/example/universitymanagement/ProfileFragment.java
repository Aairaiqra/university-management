package com.example.universitymanagement;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

public class ProfileFragment extends Fragment {
    private TextView nameValue,registrationValue,avatar;
    private ProfileStore store;
    @Override public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle state){
        MainActivity activity=(MainActivity)requireActivity();store=new ProfileStore(activity);
        LinearLayout page=Ui.page(activity);
        page.addView(Ui.hero(activity,"My profile","Manage your personal student information.",120,R.drawable.art_account));Ui.gap(page,13);
        LinearLayout info=Ui.card(activity);
        LinearLayout identity=Ui.row(activity);
        avatar=Ui.text(activity,initials(store.name()),21,Ui.WHITE,true);
        avatar.setGravity(android.view.Gravity.CENTER);avatar.setBackground(Ui.shape(activity,Ui.BLUE,11,0));
        identity.addView(avatar,Ui.lp(Ui.dp(activity,58),Ui.dp(activity,58)));
        LinearLayout person=Ui.col(activity);Ui.pad(person,12,0,0,0);
        person.addView(Ui.text(activity,"Student name",12,Ui.MUTED,false));
        nameValue=Ui.text(activity,store.name(),20,Ui.NAVY,true);person.addView(nameValue);
        identity.addView(person,new LinearLayout.LayoutParams(0,-2,1));info.addView(identity);Ui.gap(info,17);
        info.addView(Ui.rule(activity),Ui.lp(-1,Ui.dp(activity,1)));Ui.gap(info,14);
        LinearLayout detail=Ui.row(activity);detail.addView(Ui.iconTile(activity,R.drawable.ic_id));
        LinearLayout fields=Ui.col(activity);Ui.pad(fields,11,0,0,0);
        fields.addView(Ui.text(activity,"Registration number",13,Ui.MUTED,false));
        registrationValue=Ui.text(activity,store.registration(),17,Ui.INK,true);fields.addView(registrationValue);
        detail.addView(fields,new LinearLayout.LayoutParams(0,-2,1));info.addView(detail);Ui.gap(info,14);
        LinearLayout email=Ui.row(activity);email.addView(Ui.iconTile(activity,R.drawable.ic_mail));
        LinearLayout emailFields=Ui.col(activity);Ui.pad(emailFields,11,0,0,0);
        emailFields.addView(Ui.text(activity,"Email address",13,Ui.MUTED,false));
        emailFields.addView(Ui.text(activity,store.email(),15,Ui.INK,true));
        email.addView(emailFields,new LinearLayout.LayoutParams(0,-2,1));info.addView(email);Ui.gap(info,17);
        info.addView(Ui.action(activity,"Edit profile",R.drawable.ic_edit,false,this::editProfile));
        page.addView(info);Ui.gap(page,10);
        page.addView(Ui.action(activity,"View full profile",R.drawable.ic_arrow,true,activity::openProfileActivity));
        Ui.gap(page,14);
        page.addView(Ui.shortcut(activity,R.drawable.ic_people,"Student records","Open saved records or register a student",activity::openRecords));
        Ui.gap(page,12);
        page.addView(Ui.action(activity,"Sign out",R.drawable.ic_lock,false,()->new AlertDialog.Builder(activity)
                .setTitle("Sign out?").setMessage("Your saved student records will remain on this device.")
                .setNegativeButton("Cancel",null).setPositiveButton("Sign out",(dialog,which)->{
                    new SessionStore(activity).signOut();SessionStore.openLogin(activity);
                }).show()));
        return Ui.scroll(activity,page);
    }
    private static String initials(String name){
        String[] parts=name.trim().split("\\s+");
        if(parts.length==0||parts[0].isEmpty())return "S";
        String first=parts[0].substring(0,1);
        return (parts.length>1?first+parts[parts.length-1].substring(0,1):first).toUpperCase(java.util.Locale.ROOT);
    }
    private void editProfile(){
        if(!isAdded())return;MainActivity activity=(MainActivity)requireActivity();
        LinearLayout form=Ui.col(activity);Ui.pad(form,20,6,20,8);
        form.addView(Ui.text(activity,"Student name",13,Ui.MUTED,true));
        EditText name=new EditText(activity);name.setSingleLine(true);
        name.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_WORDS);name.setText(store.name());form.addView(name);
        Ui.gap(form,8);form.addView(Ui.text(activity,"Registration number",13,Ui.MUTED,true));
        EditText reg=new EditText(activity);reg.setSingleLine(true);reg.setText(store.registration());form.addView(reg);
        AlertDialog dialog=new AlertDialog.Builder(activity).setTitle("Edit student profile")
                .setView(Ui.scroll(activity,form)).setNegativeButton("Cancel",null).setPositiveButton("Save",null).create();
        dialog.setOnShowListener(d->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            String n=name.getText().toString().trim(),r=reg.getText().toString().trim();
            if(n.isEmpty()){name.setError("Enter your name");return;}
            if(r.isEmpty()){reg.setError("Enter your registration number");return;}
            try{
                if(!store.save(n,r)){reg.setError("This registration number is already in use");return;}
                nameValue.setText(n);registrationValue.setText(r);avatar.setText(initials(n));dialog.dismiss();
            }catch(android.database.sqlite.SQLiteException e){reg.setError("Unable to save changes");}
        }));dialog.show();
    }
}
