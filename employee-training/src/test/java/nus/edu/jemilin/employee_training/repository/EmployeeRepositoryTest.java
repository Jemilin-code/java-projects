package nus.edu.jemilin.employee_training.repository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import nus.edu.jemilin.employee_training.model.Course;
import nus.edu.jemilin.employee_training.model.Department;
import nus.edu.jemilin.employee_training.model.Employee;

@DataJpaTest
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Test
    void findByDepartmentId_returnsEmployee() {
        Department it = Department.builder().name("IT").build();
        departmentRepository.save(it);

        Employee alice = Employee.builder().name("Alice").department(it).build();
        employeeRepository.save(alice);

        List<Employee> itEmployees = employeeRepository.findByDepartmentId(it.getId());

        assertThat(itEmployees)
                .hasSize(1)
                .extracting(Employee::getName)
                .containsExactlyInAnyOrder("Alice");
    }

    @Test
    void findByNameContainingIgnoreCase_returnsMultipleEmployees() {
        Employee alice = Employee.builder().name("Alice").build();
        Employee bob   = Employee.builder().name("Bob").build();
        employeeRepository.save(alice);
        employeeRepository.save(bob);

        List<Employee> employees = employeeRepository.findByNameContainingIgnoreCase("B");

        assertThat(employees)
                .hasSize(1)
                .extracting(Employee::getName)
                .containsExactlyInAnyOrder("Bob");
    }
    
   @Test
void findByNamecourse_employeeWithCourse() {

    Employee davin = Employee.builder().name("Davin").build();
    employeeRepository.save(davin);

    Course javaCourse = Course.builder()
            .name("Java")
            .durationInMonths(10.0)
            .build();

    davin.getCourses().add(javaCourse);
    javaCourse.setEmployee(davin);

    employeeRepository.save(davin);

    List<Employee> courseName =
            employeeRepository.findByNameContainingIgnoreCase("Davin");

    assertThat(courseName)
            .hasSize(1)
            .flatExtracting(emp -> emp.getCourses())
            .extracting(Course::getName)
            .containsExactlyInAnyOrder("Java");
}
}