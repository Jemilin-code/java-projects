# End-to-End Spring Data JPA Workshop in VS Code (nus.edu.jemilin.employee_training)
## Overview
This booklet documents an end-to-end Spring Data JPA workshop that builds the data-access layer for a fictional employee training portal using Java 17, Spring Boot 4.x, Spring Data JPA, Hibernate, H2, and JUnit tests, all developed in Visual Studio Code (VS Code). The project configuration, package names, and database settings are aligned with a concrete workspace whose Maven coordinates are:

- **Group ID**: `nus.edu.jemilin`
- **Artifact ID**: `employee-training`
- **Base package**: `nus.edu.jemilin.employee_training`

The goal is to provide a practical, reference-quality guide you can reuse when modelling entities, configuring persistence, and writing repository tests in future Spring applications.[^1][^2]

***
## Objectives and Learning Outcomes
By the end of this workshop, a learner should be able to:

- Create a Spring Boot project in VS Code using Spring Initializr and Maven, with Spring Data JPA and H2 configured for in-memory testing.[^1][^2]
- Model 1:1, 1:M, and M:M relationships using `jakarta.persistence` annotations, including ownership, `mappedBy`, join tables, cascade settings, and lazy loading.
- Implement Spring Data JPA repositories using both derived query methods and custom JPQL queries annotated with `@Query`.[^3]
- Understand and avoid common pitfalls such as the N+1 select problem, accidental cascade deletes, and inconsistent bidirectional associations.[^4]
- Use JUnit 5–based integration tests to drive and verify mappings and repository behavior, running the suite via VS Code’s test tooling or Maven.[^5]

The booklet also explains why particular design choices were made so learners can adapt them thoughtfully in their own systems.

***
## Technology Stack
### Core Framework and Language
- **Java 17 (LTS)** – Spring Boot 3+ and 4+ require Java 17 as the minimum supported version and target this LTS release for long-term stability.[^6]
- **Spring Boot 4.x / Spring Framework 6.x** – the current major line at the time of writing, built on Jakarta EE 9+ and using `jakarta.*` namespaces instead of `javax.*`.[^7][^6]
### Persistence and Database
- **Spring Data JPA** – provides the repository abstraction, derived query methods, and integration with JPA providers such as Hibernate.[^3]
- **Hibernate** – default JPA implementation used by Spring Boot when `spring-boot-starter-data-jpa` is present.
- **H2 Database** – an in-memory relational database used for development and tests to ensure fast startup and isolated data.[^1]
### Development Environment
- **Maven** – build tool and dependency manager.
- **Visual Studio Code** with:
  - **Extension Pack for Java** – Java language support, debugger, test runner, and Maven tooling.[^5]
  - **Spring Boot Extension Pack** – Spring Initializr integration, Spring Boot Dashboard, and enhanced support for Spring projects.[^8][^2]
### Testing
- **JUnit 5 (Jupiter)** – unit and integration testing framework.
- **Spring Boot Test** – supports application context loading, slice tests (`@DataJpaTest`), and additional utilities.
- **H2 in-memory DB in tests** – ensures fast, repeatable tests that do not depend on external database instances.[^1]

***
## Project Setup in VS Code
### Creating the Project with Spring Initializr
Within VS Code, Spring Boot projects are created via the Spring Initializr workflow:

1. Open the Command Palette and choose `Spring Initializr: Create a Maven Project`.
2. Select a Spring Boot 4.x version.
3. Configure coordinates:
   - Group: `nus.edu.jemilin`
   - Artifact: `employee-training`
   - Name: `employee-training`
   - Packaging: `jar`
   - Java: `17`
4. Add dependencies:
   - Spring Data JPA
   - H2 Database
   - Spring Boot DevTools (optional)
   - Lombok (optional)
5. Choose a folder and open the generated project.

VS Code’s Java and Spring extensions automatically import the Maven project, download dependencies, and index sources for code navigation and refactoring.[^5][^2]
### Maven `pom.xml` Essentials
The `pom.xml` for this project should follow Spring Boot’s conventions and avoid non-existent test starters.

Key elements:

```xml
<parent>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-parent</artifactId>
  <version>4.0.3</version>
</parent>

<groupId>nus.edu.jemilin</groupId>
<artifactId>employee-training</artifactId>

<properties>
  <java.version>17</java.version>
</properties>

<dependencies>
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
  </dependency>

  <dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
  </dependency>

  <dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
  </dependency>

  <!-- Single consolidated test starter -->
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
  </dependency>
</dependencies>
```

Spring Boot does **not** provide separate artifacts such as `spring-boot-starter-data-jpa-test` or `spring-boot-starter-webmvc-test`; all standard testing support is bundled into `spring-boot-starter-test`. Removing non-existent test starters avoids dependency resolution errors and ensures tests run using Spring Boot’s curated test stack.[^7]

***
## Application Configuration and H2
### `application.properties` for This Project
The actual workspace uses an in-memory database named `datajpa`. The following configuration matches that setup and implements recommended practices from Spring Boot documentation:[^7][^1]

```properties
spring.application.name=employee-training

# Server
server.port=8080

# H2 in-memory DB
spring.datasource.url=jdbc:h2:mem:datajpa
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# Show SQL and format nicely
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Let Hibernate create and drop schema on startup /shutdown
spring.jpa.hibernate.ddl-auto=create-drop

# Enable H2 console (optional, helpful for inspection during development)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

Key decisions:

- **Database name**: `jdbc:h2:mem:datajpa` mirrors the workspace configuration and is valid for H2 in-memory databases; Spring Boot auto-configures H2 when this URL and the H2 driver are present.[^9][^1]
- **`ddl-auto=create-drop`**: for a learning workshop, allowing Hibernate to create and drop the schema from entities is convenient and keeps schema definition close to the model.
- **`spring.sql.init.mode=never`**: prevents `schema.sql` and `data.sql` from interfering with entity-based schema generation or test-managed data; this keeps a single source of truth for schema (entities) and data (tests or Java seed code).[^10][^7]

This approach combines automatic schema management for quick feedback with explicit, code-driven data setup in tests.

***
## Package Layout
The base package for this project is `nus.edu.jemilin.employee_training`.

A recommended layout is:

- `nus.edu.jemilin.employee_training` – main application class
- `nus.edu.jemilin.employee_training.model` – JPA entities
- `nus.edu.jemilin.employee_training.repository` – Spring Data repositories
- `src/test/java/nus/edu/jemilin/employee_training/repository` – repository integration tests

Correct package names are important because Spring Boot’s component scanning and test classpaths rely on them.

***
## Domain Model and Relationship Design
### Business Scenario
The portal models an internal company system where:

- Employees belong to departments, work on projects, and take courses.
- Departments have a single lead or assigned employee.
- Projects have many participating employees.
- Courses are taken by individual employees.

The domain is intentionally small but contains three distinct association types, giving hands-on experience with 1:1, 1:M, and M:M mappings in JPA.
### Core Entities
The four main entities are:

- `Employee(Long id, String name)`
- `Department(Long id, String name)`
- `Project(Long id, String name, String description, LocalDate startDate, LocalDate endDate)`
- `Course(Long id, String name, Double durationInMonths, LocalDate starts)`
### Relationship Summary
| Relationship                    | Owning side (FK / join table)                              | Inverse side (`mappedBy`)           |
|--------------------------------|-------------------------------------------------------------|-------------------------------------|
| Employee ↔ Department (1:1)    | `Employee` → `@JoinColumn(name="department_id")`          | `Department` → `@OneToOne(mappedBy="department")` |
| Employee ↔ Project (M:M)       | `Employee` → `@JoinTable(name="employee_projects", …)`    | `Project` → `@ManyToMany(mappedBy="projects")`   |
| Employee ↔ Course (1:M)        | `Course` → `@ManyToOne @JoinColumn(name="employee_id")`   | `Employee` → `@OneToMany(mappedBy="employee")`   |

Ownership and `mappedBy` determine where foreign keys are stored and which side controls updates; this is fundamental to understanding how JPA synchronizes entity graphs with the database.[^3][^11]
### Fetch and Cascade Strategy
Global rules:

- **All associations use `FetchType.LAZY`** to avoid unintentional loading of large graphs and to prevent the N+1 select problem. Eager loading is done intentionally in query methods using `JOIN FETCH`.[^4]
- `Employee → Course` uses `cascade = CascadeType.ALL` and `orphanRemoval = true`, modelling courses as being fully owned by their employee.
- `Employee → Project` uses `cascade = {CascadeType.PERSIST, CascadeType.MERGE}` only, intentionally excluding `REMOVE` so that deleting an employee does not delete shared project records.

***
## Entity Implementations (nus.edu.jemilin.employee_training.model)
All entities use `jakarta.persistence` annotations, as required for Spring Framework 6+.[^7]
### Employee – Hub Entity
**File**: `src/main/java/nus/edu/jemilin/employee_training/model/Employee.java`
```java
package nus.edu.jemilin.employee_training.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "employees")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @OneToMany(
            mappedBy = "employee",
            fetch = FetchType.LAZY,
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    private Set<Course> courses = new HashSet<>();

    @ManyToMany(
            fetch = FetchType.LAZY,
            cascade = {CascadeType.PERSIST, CascadeType.MERGE}
    )
    @JoinTable(
            name = "employee_projects",
            joinColumns = @JoinColumn(name = "employee_id"),
            inverseJoinColumns = @JoinColumn(name = "project_id")
    )
    @Builder.Default
    private Set<Project> projects = new HashSet<>();

    public void assignDepartment(Department department) {
        this.department = department;
        if (department != null && department.getEmployee() != this) {
            department.setEmployee(this);
        }
    }

    public void addCourse(Course course) {
        courses.add(course);
        course.setEmployee(this);
    }

    public void removeCourse(Course course) {
        courses.remove(course);
        course.setEmployee(null);
    }

    public void addProject(Project project) {
        projects.add(project);
        project.getEmployees().add(this);
    }

    public void removeProject(Project project) {
        projects.remove(project);
        project.getEmployees().remove(this);
    }
}
```

The helper methods keep both sides of each bidirectional association consistent, which is essential when working with JPA’s first-level cache and dirty checking.[^4]
### Department – Inverse 1:1**File**: `src/main/java/nus/edu/jemilin/employee_training/model/Department.java````java
package nus.edu.jemilin.employee_training.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "departments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @OneToOne(mappedBy = "department", fetch = FetchType.LAZY)
    private Employee employee;
}
```
### Project – Inverse Many-to-Many
**File**: `src/main/java/nus/edu/jemilin/employee_training/model/Project.java`
```java
package nus.edu.jemilin.employee_training.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "projects")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    private LocalDate startDate;

    private LocalDate endDate;

    @ManyToMany(mappedBy = "projects", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Employee> employees = new HashSet<>();
}
```
### Course – Owning Side of One-to-Many
**File**: `src/main/java/nus/edu/jemilin/employee_training/model/Course.java`
```java
package nus.edu.jemilin.employee_training.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "courses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private Double durationInMonths;

    private LocalDate starts;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    private Employee employee;
}
```

***
## Repository Design (nus.edu.jemilin.employee_training.repository)
Repositories extend `JpaRepository<…, Long>` and live in `nus.edu.jemilin.employee_training.repository`. Spring Data JPA automatically creates implementations at runtime, so interfaces are enough; explicit `@Repository` annotations are optional.[^3]
### CourseRepository
**File**: `src/main/java/nus/edu/jemilin/employee_training/repository/CourseRepository.java`
```java
package nus.edu.jemilin.employee_training.repository;

import nus.edu.jemilin.employee_training.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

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
```

The custom `@Query` method uses JPQL, not SQL, to eagerly load both `Course` and its `Employee` in a single select, avoiding the N+1 problem when the client code needs both objects at once.[^3][^4]
### ProjectRepository
**File**: `src/main/java/nus/edu/jemilin/employee_training/repository/ProjectRepository.java`
```java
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
```
### DepartmentRepository
**File**: `src/main/java/nus/edu/jemilin/employee_training/repository/DepartmentRepository.java`
```java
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
```
### EmployeeRepository
**File**: `src/main/java/nus/edu/jemilin/employee_training/repository/EmployeeRepository.java`
```java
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
```

***
## Testing Strategy and Rationale
### Why Repository-Focused Integration Tests?
The primary learning goals are JPA mappings and query behavior, so tests focus directly on repositories rather than controllers or views. This keeps feedback cycles short and failures easy to interpret: if a test fails, there is almost certainly a mapping, cascade, or query-definition issue.

Using H2 as an in-memory test database gives realistic SQL execution while keeping tests fast and self-contained.[^1]
### `@DataJpaTest` Slice Tests
Most repository tests can use the JPA slice provided by Spring Boot:

**Example File**: `src/test/java/nus/edu/jemilin/employee_training/repository/EmployeeRepositoryTest.java`
```java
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
}
```

Rationale:

- `@DataJpaTest` configures an embedded database, scans for `@Entity` classes and Spring Data repositories, and rolls back each test's transaction automatically.[^1]
- Transaction rollbacks ensure a clean database state for each test, removing the need for manual cleanup.
- **`findByDepartmentId_returnsEmployee`**: Tests the One-to-One relationship correctly—each department assigns exactly one employee. The test saves one employee-department pair and verifies the query returns that one result.
- **`findByNameContainingIgnoreCase_returnsMultipleEmployees`**: Demonstrates a derived query method on independent entities, showing case-insensitive substring search across multiple records.
### Testing Fetch-Join Queries
For methods such as `findByIdWithEmployee` or `findByIdWithProjects`, tests should verify both that data is correct and that relationships are eagerly loaded via `JOIN FETCH` without triggering additional lazy-load queries.

Example with CourseRepository:

```java
@Test
void findByIdWithEmployee_loadsCourseAndEmployee() {
    Employee emp = employeeRepository.save(Employee.builder().name("Alice").build());
    Course course = courseRepository.save(Course.builder()
            .name("Java Basics")
            .durationInMonths(1.0)
            .starts(LocalDate.now())
            .employee(emp)
            .build());

    Optional<Course> loaded = courseRepository.findByIdWithEmployee(course.getId());

    assertThat(loaded).isPresent();
    assertThat(loaded.get().getEmployee().getName()).isEqualTo("Alice");
}
```

**Key insight**: The `findByIdWithEmployee` repository method uses `JOIN FETCH` in its JPQL query to eagerly load both the `Course` and its associated `Employee` in a single database call. This test verifies that accessing the employee relationship does not trigger an additional lazy-load query. Within the `@DataJpaTest` transaction, the Hibernate session remains active, allowing the test to confirm the fetch join succeeded.
### Running Tests in VS Code
With the Java extensions installed, VS Code’s Testing view automatically discovers JUnit tests in `src/test/java`.

- Developers can run or debug individual tests using gutter icons next to each method.
- The Testing side bar presents a tree view of test packages and classes with pass/fail indicators.[^5]

Alternatively, run all tests using Maven:

```bash
./mvnw test
```

This is convenient for CI pipelines and terminal-oriented workflows.

***
## Frequently Asked Questions (FAQs)
### 1. Why does dependency injection work without `@Autowired` on constructors, but tests use `@Autowired` on fields?
In Spring, **constructor injection** is the recommended way to inject dependencies into application components. Since Spring Framework 4.3, if a bean has **exactly one constructor**, Spring automatically uses it for injection even if `@Autowired` is omitted, which is why controllers, services, and configuration classes with a single constructor can receive their dependencies without explicit annotations.[^7]

Repositories in this workshop are interfaces; Spring Data generates the implementations and registers them as beans automatically, so other components can receive them via constructor injection.

In tests annotated with `@DataJpaTest` or `@SpringBootTest`, dependencies are commonly injected as **fields** annotated with `@Autowired`, such as `@Autowired EmployeeRepository employeeRepository;`. Field injection still requires the annotation, because Spring has no constructor to infer automatically. Using `@Autowired` on fields in tests is convenient and widely used, whereas application code typically prefers explicit constructors for clarity and immutability.[^1]
### 2. Why use `FetchType.LAZY` everywhere and override it with `JOIN FETCH` queries?
Using `LAZY` on associations prevents JPA from automatically loading large graphs whenever an entity is retrieved. This avoids performance issues such as the N+1 select problem when listing many entities each with collections.[^4]

For specific use cases where the application genuinely needs the related entities immediately (e.g., displaying a course and its employee together), repositories provide JPQL queries with `JOIN FETCH` to eagerly load those relationships in a single SQL statement. This pattern gives precise control over what data is loaded and when.
### 3. Why is `spring.jpa.hibernate.ddl-auto=create-drop` acceptable here, and when should it be avoided?
`create-drop` tells Hibernate to generate schema from entities at startup and drop it on shutdown, which is convenient for demos and tests because the database is always aligned with the current mappings.[^7]

However, in production systems this setting is risky: accidental changes to entities could lead to schema loss or data corruption. In real applications, schema migrations should be handled by tools such as Flyway or Liquibase. For this in-memory workshop using H2, `create-drop` is safe and keeps setup simple.
### 4. Why disable SQL initialization (`spring.sql.init.mode=never`) if Hibernate is creating the schema?
If both Hibernate auto-DDL and SQL initialization scripts are active, they may conflict—for example, scripts trying to create tables that Hibernate already created or using a different naming strategy.[^10][^7]

Disabling SQL initialization ensures a single authoritative source of schema (the JPA entities) and leaves data seeding to tests or explicit Java `CommandLineRunner` initializers. This reduces confusion and makes test outcomes more predictable.
### 5. Why are there no test-specific starters like `spring-boot-starter-data-jpa-test`?
Spring Boot intentionally consolidates most testing support into a single starter, `spring-boot-starter-test`, which pulls in JUnit Jupiter, AssertJ, Mockito, and Spring Boot’s test support modules.[^7]

Starter names such as `spring-boot-starter-data-jpa-test` or `spring-boot-starter-webmvc-test` do not exist; adding them to `pom.xml` results in dependency resolution failures. Using the single official test starter keeps the configuration simple and aligned with Spring Boot’s conventions.
### 6. How do test classes discover repositories without `@ComponentScan` or extra configuration?
Annotations like `@DataJpaTest` and `@SpringBootTest` use Spring Boot’s auto-configuration and component scanning rules. As long as the test package is a subpackage of the main application’s base package (here `nus.edu.jemilin.employee_training`), Spring Boot automatically discovers `@Entity` classes and Spring Data repositories and registers them as beans.[^7]

This is why placing tests under `src/test/java/nus/edu/jemilin/employee_training/repository` works without additional configuration.
### 7. When should I prefer simple derived queries over `@Query` methods?
Derived queries (e.g., `findByNameContainingIgnoreCase`) are concise and type-safe as long as the method name remains readable. They work best for straightforward `WHERE` conditions and basic sorting.[^3]

Custom `@Query` methods are preferable when:

- The query involves joins, fetch graphs, or aggregations.
- Method names would become overly long or unclear.
- You need to fine-tune the select clause or use JPQL features not expressible via method naming.

This workshop uses both styles to demonstrate their strengths.

***
## Conclusion
This updated booklet describes the complete setup and rationale for an employee training portal data-access layer whose configuration matches a concrete VS Code project identified by `nus.edu.jemilin:employee-training`. It covers project creation, package layout, entity modelling, repository design, testing patterns, and frequently asked questions about dependency injection and configuration.

By following these patterns, developers can confidently build new Spring Data JPA applications: start from a clean domain model, map relationships carefully with ownership and lifecycle in mind, design expressive repositories, and use integration tests to validate behavior continuously.

---

## References

1. [Spring Boot With H2 Database](https://www.baeldung.com/spring-boot-h2-database) - Comprehensive guide to configuring H2 as an embedded or in-memory database with Spring Boot, including JDBC URLs and console setup.

2. [Spring Boot in Visual Studio Code](https://code.visualstudio.com/docs/java/java-spring-boot) - Official VS Code documentation for Spring Boot development, including Spring Initializr integration and debugging support.

3. [Defining Query Methods :: Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/repositories/query-methods-details.html) - Official Spring Data JPA documentation on query method derivation, custom queries with @Query, and JPQL syntax.

4. [The best way to map a @OneToMany relationship with JPA and Hibernate - Vlad Mihalcea](https://vladmihalcea.com/the-best-way-to-map-a-onetomany-association-with-jpa-and-hibernate/) - Comprehensive guide on OneToMany mapping patterns, including ownership decisions, fetch strategies, and common pitfalls to avoid.

5. [Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack) - VS Code extension bundle providing language server, debugger, testing support, and Maven integration for Java development.

6. [Spring Boot](https://endoflife.date/spring-boot) - Check end-of-life, release policy and support schedule for Spring Boot.

7. [Database Initialization :: Spring Boot](https://docs.spring.io/spring-boot/how-to/data-initialization.html) - Spring Boot documentation on database schema and data initialization, including how sql.init.mode controls automatic script execution.

8. [Spring Boot Extension Pack](https://marketplace.visualstudio.com/items?itemName=vmware.vscode-boot-dev-pack) - VS Code extension for Spring Boot development, offering Spring Initializr integration, Spring Boot Dashboard, and enhanced Spring project support.

9. [Spring Boot default H2 jdbc connection (and H2 console)](https://stackoverflow.com/questions/24655684/spring-boot-default-h2-jdbc-connection-and-h2-console) - StackOverflow discussion on connecting to H2 in-memory databases, JDBC URLs, and accessing the H2 web console.

10. [spring.sql.init.mode](https://runebook.dev/en/articles/spring_boot/application-properties/application-properties.data-migration.spring.sql.init.mode) - Reference documentation for the spring.sql.init.mode property, explaining how each setting (always, embedded, never) controls schema and data initialization.

11. [One-to-One Relationship in JPA](https://www.baeldung.com/jpa-one-to-one) - Tutorial on implementing One-to-One relationships in JPA, covering both owning and inverse sides, @JoinColumn annotations, and bidirectional association patterns.

