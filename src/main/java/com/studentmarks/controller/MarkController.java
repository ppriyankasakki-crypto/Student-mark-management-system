package com.studentmarks.controller;

import com.studentmarks.dto.StudentMarkDTO;
import com.studentmarks.service.MarkService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/marks")
public class MarkController {
    private final MarkService service;

    public MarkController(MarkService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<StudentMarkDTO> addMark(@Valid @RequestBody StudentMarkDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addMark(dto));
    }

    @GetMapping
    public List<StudentMarkDTO> getAllMarks() {
        return service.getAllMarks();
    }

    @GetMapping("/{studentId}")
    public StudentMarkDTO getMarkById(@PathVariable Integer studentId) {
        return service.getMarkById(studentId);
    }

    @PutMapping("/{studentId}")
    public StudentMarkDTO updateMark(@PathVariable Integer studentId, @Valid @RequestBody StudentMarkDTO dto) {
        return service.updateMark(studentId, dto);
    }

    @DeleteMapping("/{studentId}")
    public ResponseEntity<Void> deleteMark(@PathVariable Integer studentId) {
        service.deleteMark(studentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reports/threshold")
    public List<StudentMarkDTO> thresholdReport(@RequestParam Integer minMarks) {
        return service.getByThreshold(minMarks);
    }

    @GetMapping("/reports/subject")
    public List<StudentMarkDTO> subjectReport(@RequestParam String subject) {
        return service.getBySubject(subject);
    }

    @GetMapping("/reports/top")
    public List<StudentMarkDTO> topScorers(@RequestParam Integer limit) {
        return service.getTopScorers(limit);
    }
}
