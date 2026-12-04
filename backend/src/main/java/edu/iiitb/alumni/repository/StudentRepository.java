package edu.iiitb.alumni.repository;

import edu.iiitb.alumni.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for the {@code students} table.
 * Inherits standard CRUD and pagination from {@link JpaRepository}.
 */
public interface StudentRepository extends JpaRepository<Student, Long> {
}
