package academiadev.application.repositories;

import academiadev.domain.entities.Enrollment;
import academiadev.domain.entities.Student;

import java.util.List;

public interface EnrollmentRepository {

    void save(Enrollment enrollment);

    List<Enrollment> findByStudent(Student student);

    List<Enrollment> findAll();
}
