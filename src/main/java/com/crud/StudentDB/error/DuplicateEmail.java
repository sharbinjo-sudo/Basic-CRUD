package com.crud.StudentDB.error;

public class DuplicateEmail
        extends RuntimeException 
        {
    public DuplicateEmail(String email) 
    {
        super("A student already exists with email: " + email);
    }
}