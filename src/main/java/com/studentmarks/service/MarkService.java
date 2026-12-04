package com.studentmarks.service;

import com.studentmarks.dto.StudentMarkDTO;
import java.util.List;

public interface MarkService {
    StudentMarkDTO addMark(StudentMarkDTO dto);
    List<StudentMarkDTO> getAllMarks();
    StudentMarkDTO getMarkById(Integer studentId);
    StudentMarkDTO updateMark(Integer studentId, StudentMarkDTO dto);
    void deleteMark(Integer studentId);
    List<StudentMarkDTO> getByThreshold(Integer minMarks);
    List<StudentMarkDTO> getBySubject(String subject);
    List<StudentMarkDTO> getTopScorers(Integer limit);
}
