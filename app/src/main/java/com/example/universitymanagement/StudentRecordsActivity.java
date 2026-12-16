package com.example.universitymanagement;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Arrays;

/** Registration form and RecyclerView share one screen, with two clearly labeled sections. */
public class StudentRecordsActivity extends Activity {
    private final String[] departments={"Select department","CS","IT","SE","AI","Data Science","Other"};
    private EditText idField,nameField,emailField;
    private Spinner departmentField;
    private TextView recordsCount,status,listStatus;
    private LinearLayout tabBar,recordsPanel,empty;
    private ScrollView formScroll;
    private RecyclerView recyclerView;
    private StudentAdapter adapter;
    private UniversityDBHelper database;
    private boolean showingRecords=false;

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        if(!SessionStore.require(this))return;
        database=new UniversityDBHelper(this);
        LinearLayout root=Ui.col(this);root.setBackgroundColor(Ui.BG);
        Ui.toolBar(root,"Student registration",this::finish);
        tabBar=Ui.row(this);Ui.pad(tabBar,Ui.side(this),8,Ui.side(this),8);tabBar.setBackgroundColor(Ui.WHITE);
        root.addView(tabBar,Ui.lp(-1,-2));
        FrameLayout content=new FrameLayout(this);root.addView(content,new LinearLayout.LayoutParams(-1,0,1));
        formScroll=Ui.scroll(this,createForm());content.addView(formScroll,new FrameLayout.LayoutParams(-1,-1));
        recordsPanel=createRecords();content.addView(recordsPanel,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout bottom=Ui.bottomNav(this,Navigation.RECORDS);root.addView(bottom);setContentView(root);
        // Give keyboard entry as much vertical room as possible.
        ViewCompat.setOnApplyWindowInsetsListener(root,(view,insets)->{
            bottom.setVisibility(insets.isVisible(WindowInsetsCompat.Type.ime())?View.GONE:View.VISIBLE);
            return insets;
        });
        if(state!=null){
            idField.setText(state.getString("draftId",""));
            nameField.setText(state.getString("draftName",""));
            emailField.setText(state.getString("draftEmail",""));
            departmentField.setSelection(state.getInt("draftDepartment",0));
            showingRecords=state.getBoolean("showRecords",false);
        }
        refreshRecords();showPanel(showingRecords);
        if(!showingRecords){formScroll.getChildAt(0).requestFocus();formScroll.post(()->formScroll.scrollTo(0,0));}
    }
    private void showPanel(boolean records){
        if(records)hideKeyboard();
        showingRecords=records;
        formScroll.setVisibility(records?View.GONE:View.VISIBLE);
        recordsPanel.setVisibility(records?View.VISIBLE:View.GONE);
        Ui.reveal(records?recordsPanel:formScroll);
        tabBar.removeAllViews();
        Ui.addWeighted(tabBar,Ui.action(this,"Registration",R.drawable.ic_edit,!records,()->showPanel(false)),7);
        Ui.addWeighted(tabBar,Ui.action(this,"Saved records",R.drawable.ic_people,records,this::viewRecords),0);
    }
    private LinearLayout createForm(){
        LinearLayout page=Ui.page(this);page.setFocusableInTouchMode(true);
        page.addView(Ui.hero(this,"Register a student","Add new details or choose an existing record to edit.",112,R.drawable.art_account));
        Ui.gap(page,11);
        LinearLayout form=Ui.card(this);
        form.addView(Ui.section(this,"Student details"));Ui.gap(form,5);
        form.addView(Ui.text(this,"Use a unique Student ID for every record.",13,Ui.MUTED,false));Ui.gap(form,12);
        idField=field(form,R.drawable.ic_id,"Student ID","e.g. 004",InputType.TYPE_CLASS_NUMBER);
        nameField=field(form,R.drawable.ic_user,"Student name","Enter full name",
                InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        emailField=field(form,R.drawable.ic_mail,"Email address","student@example.com",
                InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        LinearLayout deptRow=Ui.row(this);deptRow.addView(Ui.icon(this,R.drawable.ic_building,Ui.BLUE,19));
        TextView deptLabel=Ui.text(this,"Department",13,Ui.INK,true);Ui.pad(deptLabel,7,0,0,0);
        deptRow.addView(deptLabel);form.addView(deptRow);Ui.gap(form,5);
        departmentField=new Spinner(this,Spinner.MODE_DROPDOWN);
        departmentField.setId(View.generateViewId());deptLabel.setLabelFor(departmentField.getId());
        departmentField.setBackground(Ui.shape(this,Ui.BG,11,Ui.LINE));
        departmentField.setContentDescription("Select department");
        ArrayAdapter<String> departmentAdapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,departments);
        departmentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        departmentField.setAdapter(departmentAdapter);Ui.pad(departmentField,9,3,38,3);
        departmentField.setMinimumHeight(Ui.dp(this,48));
        FrameLayout dropdown=new FrameLayout(this);
        dropdown.addView(departmentField,new FrameLayout.LayoutParams(-1,-1));
        ImageView down=Ui.icon(this,R.drawable.ic_dropdown,Ui.BLUE,22);
        FrameLayout.LayoutParams arrow=new FrameLayout.LayoutParams(Ui.dp(this,22),Ui.dp(this,22),Gravity.END|Gravity.CENTER_VERTICAL);
        arrow.rightMargin=Ui.dp(this,12);dropdown.addView(down,arrow);
        form.addView(dropdown,Ui.lp(-1,Ui.dp(this,52)));Ui.gap(form,14);
        form.addView(Ui.action(this,"Save student",R.drawable.ic_save,true,this::saveStudent));Ui.gap(form,7);
        LinearLayout actions=Ui.row(this);
        Ui.addWeighted(actions,Ui.action(this,"View records",R.drawable.ic_eye,false,this::viewRecords),7);
        Ui.addWeighted(actions,Ui.action(this,"Update",R.drawable.ic_edit,false,this::updateStudent),0);
        form.addView(actions,Ui.lp(-1,-2));Ui.gap(form,7);
        LinearLayout more=Ui.row(this);
        Ui.addWeighted(more,Ui.action(this,"Delete",R.drawable.ic_delete,false,this::deleteStudent),7);
        Ui.addWeighted(more,Ui.action(this,"Clear",R.drawable.ic_clear,false,()->{clearFields();showStatus("Form cleared.",false);}),0);
        form.addView(more,Ui.lp(-1,-2));Ui.gap(form,10);
        status=Ui.text(this,"Save a new student, or load an existing record.",13,Ui.MUTED,false);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        form.addView(status);page.addView(form);Ui.gap(page,8);
        page.addView(Ui.text(this,"Open Saved records to see or edit your stored student data.",13,Ui.MUTED,false));
        return page;
    }
    private LinearLayout createRecords(){
        LinearLayout page=Ui.page(this);
        LinearLayout countRow=Ui.row(this);
        LinearLayout title=Ui.col(this);
        title.addView(Ui.section(this,"Saved students"));
        recordsCount=Ui.text(this,"0 students",13,Ui.BLUE,true);title.addView(recordsCount);
        countRow.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        countRow.addView(Ui.action(this,"Add student",R.drawable.ic_edit,true,()->{
            clearFields();showStatus("Ready to register a new student.",false);showPanel(false);formScroll.scrollTo(0,0);
        }),Ui.lp(-2,-2));
        page.addView(countRow);Ui.gap(page,5);
        listStatus=Ui.text(this,"Choose Edit record to load that student's information.",13,Ui.MUTED,false);
        listStatus.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);page.addView(listStatus);Ui.gap(page,12);
        empty=Ui.card(this);empty.addView(Ui.iconTile(this,R.drawable.ic_people));
        Ui.gap(empty,8);empty.addView(Ui.text(this,"No student records yet",17,Ui.INK,true));
        Ui.gap(empty,4);empty.addView(Ui.text(this,"Select Add student to save your first record.",13,Ui.MUTED,false));
        page.addView(empty);
        recyclerView=new RecyclerView(this);recyclerView.setId(R.id.student_recycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));recyclerView.setClipToPadding(false);
        adapter=new StudentAdapter(this::selectStudent);recyclerView.setAdapter(adapter);
        page.addView(recyclerView,new LinearLayout.LayoutParams(-1,0,1));return page;
    }
    private EditText field(LinearLayout form,int icon,String label,String hint,int inputType){
        LinearLayout row=Ui.row(this);row.addView(Ui.icon(this,icon,Ui.BLUE,19));
        TextView title=Ui.text(this,label,13,Ui.INK,true);Ui.pad(title,7,0,0,0);
        row.addView(title);form.addView(row);Ui.gap(form,5);
        EditText field=new EditText(this);field.setId(View.generateViewId());title.setLabelFor(field.getId());
        field.setSingleLine(true);field.setTextSize(15);field.setTextColor(Ui.INK);
        field.setHintTextColor(Ui.MUTED);field.setHint(hint);field.setInputType(inputType);
        field.setBackground(Ui.shape(this,Ui.BG,11,Ui.LINE));Ui.pad(field,12,8,12,8);
        field.setMinimumHeight(Ui.dp(this,48));form.addView(field,Ui.lp(-1,-2));Ui.gap(form,10);return field;
    }
    private String value(EditText t){return t.getText().toString().trim();}
    private String validId(){
        String id=value(idField);
        if(id.isEmpty()||!id.matches("[0-9]{1,15}")){
            idField.setError("Enter a numeric Student ID (1–15 digits).");idField.requestFocus();
            showStatus("Please check the Student ID.",true);return null;
        }
        return id;
    }
    private Student readValidForm(){
        String id=validId();if(id==null)return null;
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
        try{
            if(!database.insertStudent(student)){showStatus("This ID already exists. Use Update instead.",true);return;}
            refreshRecords();clearFields();showStatus("Student "+student.getId()+" saved. Open Saved records to see it.",false);
        }catch(SQLiteException e){showStatus("Unable to save the record. Please try again.",true);}
    }
    private void updateStudent(){
        Student student=readValidForm();if(student==null)return;
        try{
            if(database.updateStudent(student)){refreshRecords();hideKeyboard();showStatus("Student "+student.getId()+" updated.",false);}
            else showStatus("No student found with ID "+student.getId()+".",true);
        }catch(SQLiteException e){showStatus("Unable to update the record.",true);}
    }
    private void deleteStudent(){
        String studentId=validId();if(studentId==null)return;
        try{
            Student student=database.getStudentById(studentId);
            if(student==null){showStatus("No student found with ID "+studentId+".",true);return;}
            new AlertDialog.Builder(this).setTitle("Delete student record?")
                    .setMessage("Delete "+student.getName()+" (ID "+studentId+") from UniversityDB?")
                    .setNegativeButton("Cancel",null).setPositiveButton("Delete",(dialog,which)->{
                        try{
                            if(database.deleteStudent(studentId)){
                                refreshRecords();clearFields();showStatus("Student "+studentId+" deleted.",false);
                            }else showStatus("Record was not found.",true);
                        }catch(SQLiteException e){showStatus("Unable to delete the record.",true);}
                    }).show();
        }catch(SQLiteException e){showStatus("Unable to find the record.",true);}
    }
    private void refreshRecords(){
        try{
            ArrayList<Student> students=database.getAllStudents();adapter.setStudents(students);
            recordsCount.setText(students.size()+(students.size()==1?" student":" students"));
            empty.setVisibility(students.isEmpty()?View.VISIBLE:View.GONE);
            recyclerView.setVisibility(students.isEmpty()?View.GONE:View.VISIBLE);
        }catch(SQLiteException e){showStatus("Unable to load the database.",true);listStatus.setText("Unable to load the database.");}
    }
    private void viewRecords(){refreshRecords();showPanel(true);}
    private void selectStudent(Student student){
        idField.setText(student.getId());nameField.setText(student.getName());emailField.setText(student.getEmail());
        int position=Arrays.asList(departments).indexOf(student.getDepartment());departmentField.setSelection(position>0?position:0);
        showStatus("Record "+student.getId()+" selected. Edit fields and choose Update or Delete.",false);
        showPanel(false);formScroll.post(()->formScroll.scrollTo(0,0));hideKeyboard();
    }
    private void clearFields(){
        idField.setText("");nameField.setText("");emailField.setText("");
        idField.setError(null);nameField.setError(null);emailField.setError(null);departmentField.setSelection(0);hideKeyboard();
    }
    private void showStatus(String message,boolean error){status.setText(message);status.setTextColor(error?0xFF9D3B45:Ui.BLUE);}
    private void hideKeyboard(){
        View focus=getCurrentFocus();if(focus!=null){
            InputMethodManager keyboard=(InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
            if(keyboard!=null)keyboard.hideSoftInputFromWindow(focus.getWindowToken(),0);focus.clearFocus();
        }
    }
    @Override public void onBackPressed(){if(showingRecords)showPanel(false);else super.onBackPressed();}
    @Override protected void onSaveInstanceState(Bundle out){
        if(idField==null){super.onSaveInstanceState(out);return;}
        out.putString("draftId",value(idField));out.putString("draftName",value(nameField));
        out.putString("draftEmail",value(emailField));out.putInt("draftDepartment",departmentField.getSelectedItemPosition());
        out.putBoolean("showRecords",showingRecords);super.onSaveInstanceState(out);
    }
    @Override protected void onDestroy(){super.onDestroy();if(database!=null)database.close();}
}
