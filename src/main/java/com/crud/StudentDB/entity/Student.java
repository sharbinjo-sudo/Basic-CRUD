package com.crud.StudentDB.entity;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false,length = 100)
    private String name;
    @Column(nullable = false)
    private LocalDate dob;
    @Column(nullable = false,unique = true,length = 255)
    private String email;
    @Column(name = "student_class",nullable = false)
    private Integer studentClass;
    protected Student(){}
    public Student(String name,LocalDate dob,String email,Integer studentClass)
    {
        this.name = name;
        this.dob = dob;
        this.email = email;
        this.studentClass = studentClass;}
    public Long getId(){
        return id;
    }
    public String getName(){
        return name;
    }
    public LocalDate getDob(){
        return dob;
    }
    public String getEmail(){
        return email;
    }
    public Integer getStudentClass(){
        return studentClass;
    }
    public void setName(String name){
        this.name = name;
    }
    public void setDob(LocalDate dob){
        this.dob = dob;
    }
    public void setEmail(String email){
        this.email = email;
    }
    public void setStudentClass(Integer studentClass){
        this.studentClass = studentClass;
    }
}