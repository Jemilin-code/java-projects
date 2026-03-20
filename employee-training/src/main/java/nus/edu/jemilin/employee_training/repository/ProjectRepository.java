package nus.edu.jemilin.employee_training.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import nus.edu.jemilin.employee_training.model.Project;


public interface ProjectRepository extends JpaRepository<Project, Long> {

    Optional<Project> findByName(String name);

    List<Project> findByNameContainingIgnoreCase(String namePart);

    List<Project> findByEndDateAfter(LocalDate date);

    @Query("""
           SELECT p FROM Project p
           WHERE p.startDate BETWEEN :start AND :end
           """)
    List<Project> findByDateRange(@Param("start") LocalDate start,
                                  @Param("end") LocalDate end);

    @Query("""
           SELECT DISTINCT p FROM Project p
           LEFT JOIN FETCH p.employees
           WHERE p.id = :id
           """)
    Optional<Project> findByIdWithEmployees(@Param("id") Long id);

    @Query("""
           SELECT DISTINCT p FROM Project p
           JOIN p.employees e
           WHERE e.id = :employeeId
           """)
    List<Project> findByEmployeeId(@Param("employeeId") Long employeeId);
}
