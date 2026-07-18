package com.crud.StudentDB.controller;

import com.crud.StudentDB.ft.StudentCreateRequest;
import com.crud.StudentDB.ft.StudentPatchRequest;
import com.crud.StudentDB.ft.StudentResponse;
import com.crud.StudentDB.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentRestController 
{
    private final StudentService studentService;
    public StudentRestController(StudentService studentService) 
    {
        this.studentService = studentService;
    }
    @GetMapping
    public ResponseEntity<List<StudentResponse>>
    getAllStudents() 
    {
        return ResponseEntity.ok(studentService.getAllStudents());
    }
    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse>
    getStudentById(@PathVariable Long id) 
    {
        return ResponseEntity.ok(studentService.getStudentById(id));
    }
    @PostMapping
    public ResponseEntity<StudentResponse>
    createStudent(@Valid @RequestBody StudentCreateRequest request
    ) 
    {
        StudentResponse createdStudent =studentService.createStudent(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdStudent.id())
                .toUri();
        return ResponseEntity
                .created(location)
                .body(createdStudent);
    }
    @PatchMapping("/{id}")
    public ResponseEntity<StudentResponse>
    patchStudent(@PathVariable Long id,@Valid @RequestBody StudentPatchRequest request) 
    {
        return ResponseEntity.ok(studentService.patchStudent(id, request));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void>
    deleteStudent(@PathVariable Long id)
    {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}