package nus.edu.jemilin.employee_training.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import nus.edu.jemilin.employee_training.model.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByNameContainingIgnoreCase(String namePart);

    @Query("""
           SELECT e FROM Employee e
           LEFT JOIN FETCH e.department
           WHERE e.id = :id
           """)
    Optional<Employee> findByIdWithDepartment(@Param("id") Long id);

    List<Employee> findByDepartmentId(Long departmentId);

    @Query("""
           SELECT DISTINCT e FROM Employee e
           LEFT JOIN FETCH e.projects
           WHERE e.id = :id
           """)
    Optional<Employee> findByIdWithProjects(@Param("id") Long id);

    @Query("""
           SELECT DISTINCT e FROM Employee e
           JOIN e.projects p
           WHERE p.id = :projectId
           """)
    List<Employee> findByProjectId(@Param("projectId") Long projectId);

    @Query("""
           SELECT DISTINCT e FROM Employee e
           LEFT JOIN FETCH e.courses
           WHERE e.id = :id
           """)
    Optional<Employee> findByIdWithCourses(@Param("id") Long id);
}
