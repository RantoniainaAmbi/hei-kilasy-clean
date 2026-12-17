package hei.school.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import hei.school.dto.response.StudentResponse;
import hei.school.dto.response.TranscriptResponse;
import hei.school.service.StudentService;

@RestController
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/students")
    public List<StudentResponse> list() {
        return studentService.listStudents();
    }

    @GetMapping("/students/{id}/transcript")
    public ResponseEntity<TranscriptResponse> transcript(@PathVariable long id) {
        TranscriptResponse report = studentService.transcript(id);
        if (report == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(report);
    }
}
