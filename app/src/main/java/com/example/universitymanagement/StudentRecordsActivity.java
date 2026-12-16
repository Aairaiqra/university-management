package com.example.universitymanagement;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.view.View;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Arrays;

/** Registration form with all five assignment controls and permanent SQLite CRUD. */
public class StudentRecordsActivity extends Activity {
    private final String[] departments={"Select department","CS","IT","SE","AI","Data Science","Other"};
    private EditText idField,nameField,emailField;
    private Spinner departmentField;
    private TextView recordsCount,status;
    private RecyclerView recyclerView;
    private StudentAdapter adapter;
    private UniversityDBHelper database;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        database=new UniversityDBHelper(this);
        LinearLayout root=Ui.col(this);root.setBackgroundColor(Ui.BG);
        Ui.toolBar(root,"Student registration",this::finish);
        recyclerView=new RecyclerView(this);
        recyclerView.setId(R.id.student_recycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setClipToPadding(false);Ui.pad(recyclerView,16,16,16,18);
        // The form is a header; each student card is a recycled item.
        adapter=new StudentAdapter(createForm(),this::selectStudent);
        recyclerView.setAdapter(adapter);
        root.addView(recyclerView,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
        if(state!=null) {
            idField.setText(state.getString("draftId",""));
            nameField.setText(state.getString("draftName",""));
            emailField.setText(state.getString("draftEmail",""));
            departmentField.setSelection(state.getInt("draftDepartment",0));
        }
        refresh(false);
    }
    private View createForm() {
        LinearLayout header=Ui.col(this);
        header.addView(Ui.hero(this,"Student records","Register and manage student details.",150));
        Ui.gap(header,12);
        LinearLayout form=Ui.card(this);
        form.setFocusableInTouchMode(true);
        form.addView(Ui.section(this,"Registration form"));Ui.gap(form,4);
        form.addView(Ui.text(this,"Enter a unique ID or select a saved record below.",13,Ui.MUTED,false));
        Ui.gap(form,13);
        idField=field(form,R.drawable.ic_id,"Student ID","e.g. 004",InputType.TYPE_CLASS_NUMBER);
        nameField=field(form,R.drawable.ic_user,"Student name","Enter full name",
                InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        emailField=field(form,R.drawable.ic_mail,"Email address","student@example.com",
                InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        LinearLayout row=Ui.row(this);
        row.addView(Ui.icon(this,R.drawable.ic_building,Ui.BLUE,19));
        TextView deptLabel=Ui.text(this,"Department",13,Ui.INK,true);
        Ui.pad(deptLabel,7,0,0,0);row.addView(deptLabel);
        form.addView(row);Ui.gap(form,5);
        departmentField=new Spinner(this,Spinner.MODE_DROPDOWN);
        departmentField.setId(View.generateViewId());deptLabel.setLabelFor(departmentField.getId());
        departmentField.setBackground(Ui.shape(this,Ui.BG,11,Ui.LINE));
        // Draw a matching vector dropdown arrow above the native Spinner.
        departmentField.setContentDescription("Select department");
        ArrayAdapter<String> departmentsAdapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,departments);
        departmentsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        departmentField.setAdapter(departmentsAdapter);
        Ui.pad(departmentField,9,3,9,3);
        departmentField.setMinimumHeight(Ui.dp(this,48));
        FrameLayout dropdown=new FrameLayout(this);
        dropdown.addView(departmentField,new FrameLayout.LayoutParams(-1,-1));
        ImageView down=Ui.icon(this,R.drawable.ic_dropdown,Ui.BLUE,22);
        FrameLayout.LayoutParams downParams=new FrameLayout.LayoutParams(Ui.dp(this,22),Ui.dp(this,22),Gravity.END|Gravity.CENTER_VERTICAL);
        downParams.rightMargin=Ui.dp(this,12);
        dropdown.addView(down,downParams);
        form.addView(dropdown,Ui.lp(-1,Ui.dp(this,48)));
        Ui.gap(form,15);
        LinearLayout actions=Ui.row(this);
        Ui.addWeighted(actions,Ui.action(this,"Save",R.drawable.ic_save,true,this::saveStudent),6);
        Ui.addWeighted(actions,Ui.action(this,"View",R.drawable.ic_eye,false,()->refresh(true)),6);
        Ui.addWeighted(actions,Ui.action(this,"Update",R.drawable.ic_edit,false,this::updateStudent),0);
        form.addView(actions,Ui.lp(-1,-2));Ui.gap(form,7);
        LinearLayout more=Ui.row(this);
        Ui.addWeighted(more,Ui.action(this,"Delete",R.drawable.ic_delete,false,this::deleteStudent),7);
        Ui.addWeighted(more,Ui.action(this,"Clear",R.drawable.ic_clear,false,()->{
            clearFields();showStatus("Form cleared.",false);
        }),0);
        form.addView(more,Ui.lp(-1,-2));
        Ui.gap(form,7);
        status=Ui.text(this,"Ready to manage records.",13,Ui.MUTED,false);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        form.addView(status);
        header.addView(form);Ui.gap(header,17);
        LinearLayout section=Ui.row(this);
        section.addView(Ui.section(this,"Student records"),new LinearLayout.LayoutParams(0,-2,1));
        recordsCount=Ui.text(this,"0 students",13,Ui.BLUE,true);
        section.addView(recordsCount);header.addView(section);Ui.gap(header,4);
        header.addView(Ui.text(this,"Tap any record to load its ID and details into the form.",12,Ui.MUTED,false));
        Ui.gap(header,10);
        return header;
    }
    private EditText field(LinearLayout form,int icon,String label,String hint,int inputType){
        LinearLayout row=Ui.row(this);
        row.addView(Ui.icon(this,icon,Ui.BLUE,19));
        TextView title=Ui.text(this,label,13,Ui.INK,true);
        Ui.pad(title,7,0,0,0);row.addView(title);form.addView(row);Ui.gap(form,5);
        EditText field=new EditText(this);
        field.setId(View.generateViewId());title.setLabelFor(field.getId());
        field.setSingleLine(true);field.setTextSize(15);field.setTextColor(Ui.INK);
        field.setHintTextColor(Ui.MUTED);field.setHint(hint);field.setInputType(inputType);
        field.setBackground(Ui.shape(this,Ui.BG,11,Ui.LINE));Ui.pad(field,12,5,12,5);
        field.setMinimumHeight(Ui.dp(this,48));
        form.addView(field,Ui.lp(-1,Ui.dp(this,48)));
        Ui.gap(form,10);
        return field;
    }
    private String value(EditText t){return t.getText().toString().trim();}
    private String validId(){
        String id=value(idField);
        if(id.isEmpty()||!id.matches("[0-9]{1,15}")) {
            idField.setError("Enter a numeric Student ID (1–15 digits).");
            idField.requestFocus();showStatus("Please check the Student ID.",true);return null;
        }
        return id;
    }
    private Student readValidForm(){
        String id=validId();
        if(id==null)return null;
        String name=value(nameField),email=value(emailField);
        if(name.isEmpty()){nameField.setError("Enter the student's name.");nameField.requestFocus();return null;}
        if(!Patterns.EMAIL_ADDRESS.matcher(email).matches()){
            emailField.setError("Enter a valid email address.");emailField.requestFocus();return null;
        }
        if(departmentField.getSelectedItemPosition()==0){
            showStatus("Please select a department.",true);departmentField.performClick();return null;
        }
        return new Student(id,name,email,departmentField.getSelectedItem().toString());
    }
    private void saveStudent(){
        Student student=readValidForm();if(student==null)return;
        try {
            if(!database.insertStudent(student)){
                showStatus("This Student ID already exists. Use Update instead.",true);return;
            }
            refresh(false);clearFields();showStatus("Student "+student.getId()+" saved.",false);
        }catch(SQLiteException e){showStatus("Unable to save the record. Please try again.",true);}
    }
    private void updateStudent(){
        Student student=readValidForm();if(student==null)return;
        try {
            if(database.updateStudent(student)){
                refresh(false);hideKeyboard();showStatus("Student "+student.getId()+" updated.",false);
            } else showStatus("No student found with ID "+student.getId()+".",true);
        }catch(SQLiteException e){showStatus("Unable to update the record.",true);}
    }
    private void deleteStudent(){
        String studentId=validId();if(studentId==null)return;
        try {
            Student student=database.getStudentById(studentId);
            if(student==null){showStatus("No student found with ID "+studentId+".",true);return;}
            new AlertDialog.Builder(this).setTitle("Delete student record?")
                    .setMessage("Delete "+student.getName()+" (ID "+studentId+") from UniversityDB?")
                    .setNegativeButton("Cancel",null).setPositiveButton("Delete",(dialog,which)->{
                        try{
                            if(database.deleteStudent(studentId)){
                                refresh(false);clearFields();showStatus("Student "+studentId+" deleted.",false);
                            }else showStatus("Record was not found.",true);
                        }catch(SQLiteException e){showStatus("Unable to delete the record.",true);}
                    }).show();
        }catch(SQLiteException e){showStatus("Unable to find the record.",true);}
    }
    private void refresh(boolean scrollToRecords) {
        try{
            ArrayList<Student> students=database.getAllStudents();
            adapter.setStudents(students);
            recordsCount.setText(students.size()+(students.size()==1?" student":" students"));
            if(scrollToRecords){
                hideKeyboard();showStatus("Showing all "+students.size()+" student records.",false);
                recyclerView.post(()->recyclerView.smoothScrollToPosition(1));
            }
        }catch(SQLiteException e){showStatus("Unable to load the database.",true);}
    }
    private void selectStudent(Student student){
        idField.setText(student.getId());nameField.setText(student.getName());emailField.setText(student.getEmail());
        int position=Arrays.asList(departments).indexOf(student.getDepartment());
        departmentField.setSelection(position>0?position:0);
        showStatus("Record "+student.getId()+" selected. Choose Update or Delete.",false);
        recyclerView.scrollToPosition(0);hideKeyboard();
    }
    private void clearFields(){
        idField.setText("");nameField.setText("");emailField.setText("");
        idField.setError(null);nameField.setError(null);emailField.setError(null);
        departmentField.setSelection(0);hideKeyboard();
    }
    private void showStatus(String message,boolean error){
        status.setText(message);status.setTextColor(error?0xFF9D3B45:Ui.BLUE);
    }
    private void hideKeyboard(){
        View focus=getCurrentFocus();
        if(focus!=null){
            ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE))
                    .hideSoftInputFromWindow(focus.getWindowToken(),0);
            focus.clearFocus();
        }
    }
    @Override protected void onSaveInstanceState(Bundle out){
        out.putString("draftId",value(idField));out.putString("draftName",value(nameField));
        out.putString("draftEmail",value(emailField));out.putInt("draftDepartment",departmentField.getSelectedItemPosition());
        super.onSaveInstanceState(out);
    }
    @Override protected void onDestroy(){super.onDestroy();if(database!=null)database.close();}
}
