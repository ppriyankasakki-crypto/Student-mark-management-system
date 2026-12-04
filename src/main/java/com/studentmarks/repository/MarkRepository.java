package com.studentmarks.repository;

import com.studentmarks.entity.StudentMark;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface MarkRepository extends JpaRepository<StudentMark, Integer> {
    List<StudentMark> findByMarksGreaterThanEqual(Integer minMarks);

    List<StudentMark> findBySubjectIgnoreCase(String subject);

    // Pageable supplies the requested N limit; explicit JPQL keeps the specification's method name.
    @Query("select s from StudentMark s order by s.marks desc, s.studentId asc")
    Page<StudentMark> findTopNByOrderByMarksDesc(Pageable pageable);
}
