package com.studentmarks.service;

import com.studentmarks.dto.StudentMarkDTO;
import com.studentmarks.entity.StudentMark;
import com.studentmarks.exception.ResourceNotFoundException;
import com.studentmarks.repository.MarkRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MarkServiceImpl implements MarkService {
    private final MarkRepository repository;

    public MarkServiceImpl(MarkRepository repository) {
        this.repository = repository;
    }

    @Override
    public StudentMarkDTO addMark(StudentMarkDTO dto) {
        validate(dto);
        StudentMark mark = new StudentMark(null, clean(dto.getStudentName()), clean(dto.getSubject()),
                dto.getMarks(), dto.getExamDate());
        return toDTO(repository.save(mark));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> getAllMarks() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "studentId")).stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StudentMarkDTO getMarkById(Integer studentId) {
        return toDTO(findEntity(studentId));
    }

    @Override
    public StudentMarkDTO updateMark(Integer studentId, StudentMarkDTO dto) {
        validate(dto);
        StudentMark mark = findEntity(studentId);
        mark.setStudentName(clean(dto.getStudentName()));
        mark.setSubject(clean(dto.getSubject()));
        mark.setMarks(dto.getMarks());
        mark.setExamDate(dto.getExamDate());
        return toDTO(repository.save(mark));
    }

    @Override
    public void deleteMark(Integer studentId) {
        repository.delete(findEntity(studentId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> getByThreshold(Integer minMarks) {
        if (minMarks == null || minMarks < 0 || minMarks > 100) {
            throw new IllegalArgumentException("minMarks must be between 0 and 100");
        }
        return repository.findByMarksGreaterThanEqual(minMarks).stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> getBySubject(String subject) {
        if (subject == null || subject.isBlank()) throw new IllegalArgumentException("subject must not be blank");
        return repository.findBySubjectIgnoreCase(subject.trim()).stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentMarkDTO> getTopScorers(Integer limit) {
        if (limit == null || limit < 1 || limit > 100) {
            throw new IllegalArgumentException("limit must be between 1 and 100");
        }
        return repository.findTopNByOrderByMarksDesc(PageRequest.of(0, limit)).getContent()
                .stream().map(this::toDTO).toList();
    }

    private StudentMark findEntity(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student mark not found with ID: " + id));
    }

    private void validate(StudentMarkDTO dto) {
        if (dto.getStudentName() == null || dto.getStudentName().isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank");
        }
        if (dto.getSubject() == null || dto.getSubject().isBlank()) {
            throw new IllegalArgumentException("Subject must not be blank");
        }
        if (dto.getMarks() == null || dto.getMarks() < 0 || dto.getMarks() > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100");
        }
        if (dto.getExamDate() == null) throw new IllegalArgumentException("Exam date is required");
    }

    private String clean(String value) { return value.trim(); }

    private StudentMarkDTO toDTO(StudentMark mark) {
        return new StudentMarkDTO(mark.getStudentId(), mark.getStudentName(), mark.getSubject(),
                mark.getMarks(), mark.getExamDate());
    }
}
