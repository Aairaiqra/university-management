package com.example.universitymanagement;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

/** Adapter binds the saved SQLite records to reusable student cards. */
public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {
    private final ArrayList<Student> students=new ArrayList<>();
    private final OnStudentClick callback;
    interface OnStudentClick {void onStudentClick(Student student);}
    StudentAdapter(OnStudentClick callback){this.callback=callback;}
    public void setStudents(List<Student> updated){students.clear();students.addAll(updated);notifyDataSetChanged();}
    @Override public int getItemCount(){return students.size();}
    @NonNull @Override public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent,int type){
        Context c=parent.getContext();
        LinearLayout outer=Ui.col(c);Ui.pad(outer,0,0,0,9);
        outer.setLayoutParams(new RecyclerView.LayoutParams(-1,-2));
        LinearLayout card=Ui.card(c);outer.addView(card,Ui.lp(-1,-2));
        LinearLayout identity=Ui.row(c);card.addView(identity);
        identity.addView(Ui.iconTile(c,R.drawable.ic_user,Ui.WHITE,Ui.BLUE));
        LinearLayout texts=Ui.col(c);Ui.pad(texts,11,0,0,0);
        TextView name=Ui.text(c,"",16,Ui.INK,true), id=Ui.text(c,"",12,Ui.BLUE,true);
        texts.addView(name);Ui.gap(texts,2);texts.addView(id);
        identity.addView(texts,new LinearLayout.LayoutParams(0,-2,1));Ui.gap(card,11);
        TextView email=Ui.text(c,"",14,Ui.MUTED,false);card.addView(email);Ui.gap(card,5);
        TextView dept=Ui.text(c,"",13,Ui.INK,true);card.addView(dept);
        Ui.gap(card,12);LinearLayout edit=Ui.action(c,"Edit record",R.drawable.ic_edit,false,()->{});card.addView(edit);
        return new StudentViewHolder(outer,card,edit,name,id,email,dept);
    }
    @Override public void onBindViewHolder(@NonNull StudentViewHolder h,int position){
        Student student=students.get(position);
        h.name.setText(student.getName());h.id.setText("Student ID  "+student.getId());
        h.email.setText(student.getEmail());h.department.setText("Department  ·  "+student.getDepartment());
        Ui.clickable(h.card,Ui.WHITE,Ui.LINE,18,()->callback.onStudentClick(student));
        h.edit.setOnClickListener(v->callback.onStudentClick(student));
        h.card.setContentDescription(student.getName()+", Student ID "+student.getId()+", "+student.getEmail()+", "+student.getDepartment()+". Tap to edit.");
    }
    static final class StudentViewHolder extends RecyclerView.ViewHolder{
        final LinearLayout card,edit;final TextView name,id,email,department;
        StudentViewHolder(View root,LinearLayout card,LinearLayout edit,TextView name,TextView id,TextView email,TextView dept){
            super(root);this.card=card;this.edit=edit;this.name=name;this.id=id;this.email=email;this.department=dept;
        }
    }
}
