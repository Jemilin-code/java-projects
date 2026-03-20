package nus.edu.jemilin.employee_training.repository;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import nus.edu.jemilin.employee_training.model.Department;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    Optional<Department> findByName(String name);

    List<Department> findByNameContainingIgnoreCase(String namePart);

    @Query("""
           SELECT d FROM Department d
           LEFT JOIN FETCH d.employee
           WHERE d.id = :id
           """)
    Optional<Department> findByIdWithEmployee(@Param("id") Long id);

    @Query("""
           SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END
           FROM Department d
           WHERE d.id = :id AND d.employee IS NOT NULL
           """)
    boolean hasEmployee(@Param("id") Long id);
}
