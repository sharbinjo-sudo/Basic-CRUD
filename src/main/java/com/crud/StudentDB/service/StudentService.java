package com.crud.StudentDB.service;

import com.crud.StudentDB.ft.StudentCreateRequest;
import com.crud.StudentDB.ft.StudentPatchRequest;
import com.crud.StudentDB.ft.StudentResponse;
import com.crud.StudentDB.entity.Student;
import com.crud.StudentDB.error.DuplicateEmail;
import com.crud.StudentDB.error.StudentNotFound;
import com.crud.StudentDB.repository.StudentRepository;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class StudentService {
    private final StudentRepository studentRepository;
    public StudentService(StudentRepository studentRepository)
    {this.studentRepository = studentRepository;}
    public List<StudentResponse> getAllStudents()
    {
        return studentRepository
                .findAll(Sort.by(Sort.Direction.ASC,"id"))
                .stream()
                .map(this::toResponse)
                .toList();
            }
    public StudentResponse getStudentById(Long id) 
    {
        Student student = findStudentById(id);
        return toResponse(student);
    }
    @Transactional
    public StudentResponse createStudent(StudentCreateRequest request)
    {
        String normalizedEmail =normalizeEmail(request.email());
        if(studentRepository.existsByEmailIgnoreCase(normalizedEmail))
            {
            throw new DuplicateEmail(normalizedEmail);
        }
        Student student = new Student(normalizeName(request.name()),request.dob(),normalizedEmail,request.studentClass());
        Student savedStudent=studentRepository.save(student);
        return toResponse(savedStudent);
    }
    @Transactional
    public StudentResponse patchStudent(Long id,StudentPatchRequest request)
    {
        validatePatchRequest(request);
        Student student = findStudentById(id);
        if (request.name()!=null)
            {
            student.setName(normalizeName(request.name()));
        }
        if (request.dob() != null) 
            {
            student.setDob(request.dob());
        }
        if (request.email() != null)
            {
            String normalizedEmail =normalizeEmail(request.email());
            boolean emailChanged =!normalizedEmail.equalsIgnoreCase(student.getEmail());
            if (emailChanged &&studentRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail,id))
                {
                    throw new DuplicateEmail(normalizedEmail);
                }
            student.setEmail(normalizedEmail);
        }
        if (request.studentClass()!=null)
            {
            student.setStudentClass(request.studentClass());
        }
        Student updatedStudent=studentRepository.save(student);
        return toResponse(updatedStudent);
    }
    @Transactional
    public void deleteStudent(Long id) 
    {
        Student student = findStudentById(id);
        studentRepository.delete(student);
    }
    private Student findStudentById(Long id) 
    {
        return studentRepository
                .findById(id)
                .orElseThrow(()->new StudentNotFound(id));
            }
    private void validatePatchRequest(StudentPatchRequest request)
    {
        boolean containsNoFields=request.name()==null&&request.dob()==null&&request.email()==null&&request.studentClass() == null;
        if (containsNoFields) 
            {
            throw new IllegalArgumentException("Provide at least one field to update");
        }
        }
    private String normalizeName(String name)
    {
        return name
                .trim()
                .replaceAll("\\s+"," ");
            }
    private String normalizeEmail(String email)
    {
        return email
                .trim()
                .toLowerCase(Locale.ROOT);
            }
    private StudentResponse toResponse(Student student)
    {
        return new StudentResponse(student.getId(),student.getName(),student.getDob(),student.getEmail(),student.getStudentClass());
    }
            }