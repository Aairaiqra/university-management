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

/** Profile tab allows the demo identity to be changed and passed through an Intent. */
public class ProfileFragment extends Fragment {
    private TextView nameValue,registrationValue;
    private ProfileStore store;
    @Override public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle state) {
        MainActivity activity=(MainActivity)requireActivity();
        store=new ProfileStore(activity);
        LinearLayout page=Ui.page(activity);
        page.addView(Ui.hero(activity,"My profile","Keep your student identity up to date.",153));
        Ui.gap(page,20);
        LinearLayout info=Ui.card(activity);
        info.addView(Ui.iconTile(activity,R.drawable.ic_user));Ui.gap(info,10);
        info.addView(Ui.text(activity,"Student name",13,Ui.MUTED,false));
        nameValue=Ui.text(activity,store.name(),21,Ui.NAVY,true);info.addView(nameValue);
        Ui.gap(info,17);
        info.addView(Ui.text(activity,"Registration number",13,Ui.MUTED,false));
        registrationValue=Ui.text(activity,store.registration(),18,Ui.INK,true);info.addView(registrationValue);
        Ui.gap(info,20);
        info.addView(Ui.action(activity,"Edit my profile",R.drawable.ic_edit,false,this::editProfile));
        page.addView(info);
        Ui.gap(page,12);
        page.addView(Ui.action(activity,"Open full profile",R.drawable.ic_arrow,true,activity::openProfileActivity));
        Ui.gap(page,20);
        page.addView(Ui.shortcut(activity,R.drawable.ic_people,"Student records","Manage university registration records",activity::openRecords));
        return Ui.scroll(activity,page);
    }
    private void editProfile() {
        if(!isAdded())return;
        MainActivity activity=(MainActivity)requireActivity();
        LinearLayout form=Ui.col(activity);Ui.pad(form,20,6,20,8);
        form.addView(Ui.text(activity,"Student name",13,Ui.MUTED,true));
        EditText name=new EditText(activity);
        name.setSingleLine(true);name.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        name.setText(store.name());form.addView(name);
        Ui.gap(form,8);form.addView(Ui.text(activity,"Registration number",13,Ui.MUTED,true));
        EditText reg=new EditText(activity);reg.setSingleLine(true);reg.setText(store.registration());form.addView(reg);
        AlertDialog dialog=new AlertDialog.Builder(activity).setTitle("Edit student profile")
                .setView(form).setNegativeButton("Cancel",null).setPositiveButton("Save",null).create();
        dialog.setOnShowListener(d->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            String n=name.getText().toString().trim(),r=reg.getText().toString().trim();
            if(n.isEmpty()){name.setError("Enter your name");return;}
            if(r.isEmpty()){reg.setError("Enter your registration number");return;}
            store.save(n,r);nameValue.setText(n);registrationValue.setText(r);dialog.dismiss();
        }));
        dialog.show();
    }
}
