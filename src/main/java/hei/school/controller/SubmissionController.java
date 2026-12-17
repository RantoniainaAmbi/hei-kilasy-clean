package hei.school.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import hei.school.dto.request.GradeRequest;
import hei.school.dto.request.SubmitRequest;
import hei.school.dto.response.GradeResponse;
import hei.school.dto.response.SubmissionResponse;
import hei.school.service.GradeService;
import hei.school.service.SubmissionService;

@RestController
public class SubmissionController {

    private final SubmissionService submissionService;
    private final GradeService gradeService;

    public SubmissionController(SubmissionService submissionService, GradeService gradeService) {
        this.submissionService = submissionService;
        this.gradeService = gradeService;
    }

    @PostMapping("/exercises/{id}/submissions")
    public ResponseEntity<SubmissionResponse> submit(@PathVariable long id, @RequestBody @Valid SubmitRequest request) {
        return ResponseEntity.status(201).body(submissionService.submit(id, request));
    }

    @GetMapping("/submissions/{id}")
    public ResponseEntity<SubmissionResponse> get(@PathVariable long id) {
        return ResponseEntity.ok(submissionService.getSubmission(id));
    }

    @PutMapping("/submissions/{id}/grade")
    public ResponseEntity<GradeResponse> grade(@PathVariable long id, @RequestBody @Valid GradeRequest request) {
        return ResponseEntity.ok(gradeService.grade(id, request));
    }
}
