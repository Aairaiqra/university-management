package com.example.universitymanagement;

/** Immutable student row used by the SQLite helper and RecyclerView adapter. */
public final class Student {
    private final String id,name,email,department;
    public Student(String id,String name,String email,String department){
        this.id=id;this.name=name;this.email=email;this.department=department;
    }
    public String getId(){return id;}
    public String getName(){return name;}
    public String getEmail(){return email;}
    public String getDepartment(){return department;}
}
