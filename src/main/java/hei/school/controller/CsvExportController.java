package hei.school.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import hei.school.service.StudentService;

/**
 * Grades export for the registrar's office (opened in Excel, semicolon separator).
 */
@RestController
public class CsvExportController {

    private final StudentService studentService;

    public CsvExportController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/exports/grades.csv")
    public ResponseEntity<String> export() {
        String csv = studentService.exportGradesCsv();
        return ResponseEntity.ok()
                .header("Content-Type", "text/csv; charset=UTF-8")
                .header("Content-Disposition", "attachment; filename=\"notes-kilasy.csv\"")
                .body(csv);
    }
}
