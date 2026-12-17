package hei.school.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import hei.school.dto.request.CreateExerciseRequest;
import hei.school.dto.request.StartExerciseRequest;
import hei.school.dto.response.ExerciseResponse;
import hei.school.dto.response.StartExerciseResponse;
import hei.school.service.ExerciseService;

@RestController
public class ExerciseController {

    private final ExerciseService exerciseService;

    public ExerciseController(ExerciseService exerciseService) {
        this.exerciseService = exerciseService;
    }

    @GetMapping("/exercises")
    public List<ExerciseResponse> list() {
        return exerciseService.list();
    }

    @GetMapping("/exercises/{id}")
    public ResponseEntity<ExerciseResponse> get(@PathVariable long id) {
        return ResponseEntity.ok(exerciseService.get(id));
    }

    @PostMapping("/exercises")
    public ResponseEntity<ExerciseResponse> create(@RequestBody @Valid CreateExerciseRequest request) {
        return ResponseEntity.status(201).body(exerciseService.create(request));
    }

    @PostMapping("/exercises/{id}/start")
    public ResponseEntity<StartExerciseResponse> start(@PathVariable long id,
            @RequestBody @Valid StartExerciseRequest request) {
        return ResponseEntity.ok(exerciseService.start(id, request));
    }
}
