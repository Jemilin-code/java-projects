package nus.edu.jemilin.employee_training.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import nus.edu.jemilin.employee_training.model.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByNameContainingIgnoreCase(String namePart);

    List<Course> findByStartsAfter(LocalDate date);

    List<Course> findByDurationInMonthsLessThanEqual(Double maxDuration);

    List<Course> findByEmployeeId(Long employeeId);

    @Query("""
           SELECT c FROM Course c
           JOIN FETCH c.employee
           WHERE c.id = :id
           """)
    Optional<Course> findByIdWithEmployee(@Param("id") Long id);

    List<Course> findByEmployeeIdAndStartsAfter(Long employeeId, LocalDate date);
}
