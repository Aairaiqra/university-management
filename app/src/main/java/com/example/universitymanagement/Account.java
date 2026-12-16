package com.example.universitymanagement;

/** Profile fields belong to the local account; passwords are never exposed here. */
final class Account {
    final long id;
    final String name,email,registration;
    Account(long id,String name,String email,String registration){
        this.id=id;this.name=name;this.email=email;this.registration=registration;
    }
}
