package com.example.universitymanagement;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

/** RecyclerView adapter binds student models to reusable StudentViewHolder instances.
 *  A registration form header and empty-state row share the same scrolling list.
 */
public class StudentAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int HEADER=0, STUDENT=1, EMPTY=2;
    private final ArrayList<Student> students=new ArrayList<>();
    private final View formHeader;
    private final OnStudentClick callback;

    interface OnStudentClick { void onStudentClick(Student student); }
    StudentAdapter(View formHeader,OnStudentClick callback){
        this.formHeader=formHeader;this.callback=callback;
    }
    public void setStudents(List<Student> updated){
        students.clear();
        students.addAll(updated);
        notifyDataSetChanged();
    }
    @Override public int getItemCount(){return 1+Math.max(1,students.size());}
    @Override public int getItemViewType(int position){
        return position==0?HEADER:(students.isEmpty()?EMPTY:STUDENT);
    }
    @NonNull @Override public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent,int type){
        Context c=parent.getContext();
        if(type==HEADER) {
            FrameLayout frame=new FrameLayout(c);
            frame.setLayoutParams(new RecyclerView.LayoutParams(-1,-2));
            if(formHeader.getParent() instanceof ViewGroup)
                ((ViewGroup)formHeader.getParent()).removeView(formHeader);
            frame.addView(formHeader,new FrameLayout.LayoutParams(-1,-2));
            return new HeaderHolder(frame);
        }
        LinearLayout outer=Ui.col(c);Ui.pad(outer,0,0,0,9);
        outer.setLayoutParams(new RecyclerView.LayoutParams(-1,-2));
        LinearLayout card=Ui.card(c);outer.addView(card,Ui.lp(-1,-2));
        if(type==EMPTY){
            card.addView(Ui.text(c,"No student records yet",16,Ui.INK,true));
            Ui.gap(card,4);card.addView(Ui.text(c,"Use the registration form to save your first record.",13,Ui.MUTED,false));
            return new HeaderHolder(outer);
        }
        LinearLayout line=Ui.row(c);card.addView(line);
        line.addView(Ui.iconTile(c,R.drawable.ic_user));
        LinearLayout texts=Ui.col(c);Ui.pad(texts,12,0,4,0);
        TextView name=Ui.text(c,"",16,Ui.INK,true);
        TextView id=Ui.text(c,"",12,Ui.BLUE,true);
        texts.addView(name);Ui.gap(texts,2);texts.addView(id);
        line.addView(texts,new LinearLayout.LayoutParams(0,-2,1));
        line.addView(Ui.icon(c,R.drawable.ic_chevron,Ui.MUTED,18));
        Ui.gap(card,10);
        TextView email=Ui.text(c,"",14,Ui.MUTED,false);card.addView(email);
        Ui.gap(card,4);
        TextView dept=Ui.text(c,"",13,Ui.INK,true);card.addView(dept);
        return new StudentViewHolder(outer,card,name,id,email,dept);
    }
    @Override public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder,int position){
        if(!(holder instanceof StudentViewHolder))return;
        Student student=students.get(position-1);
        StudentViewHolder h=(StudentViewHolder)holder;
        h.name.setText(student.getName());
        h.id.setText("ID  "+student.getId());
        h.email.setText(student.getEmail());
        h.department.setText("Department  •  "+student.getDepartment());
        Ui.clickable(h.card,Ui.WHITE,Ui.LINE,18,()->callback.onStudentClick(student));
        h.card.setContentDescription(student.getName()+", ID "+student.getId()+", "+student.getEmail()+
                ", "+student.getDepartment()+". Select to edit.");
    }
    static final class HeaderHolder extends RecyclerView.ViewHolder {
        HeaderHolder(View view){super(view);}
    }
    // The ViewHolder caches references instead of recreating views on every bind.
    static final class StudentViewHolder extends RecyclerView.ViewHolder {
        final LinearLayout card;
        final TextView name,id,email,department;
        StudentViewHolder(View root,LinearLayout card,TextView name,TextView id,TextView email,TextView dept){
            super(root);this.card=card;this.name=name;this.id=id;this.email=email;this.department=dept;
        }
    }
}
