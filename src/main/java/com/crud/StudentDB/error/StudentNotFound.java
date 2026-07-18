package com.crud.StudentDB.error;

public class StudentNotFound
        extends RuntimeException 
        {
    public StudentNotFound(Long id) 
    {
        super("Student not found with ID: " + id);
    }
}