package academiadev.infrastructure.persistence;

import academiadev.application.repositories.EnrollmentRepository;
import academiadev.domain.entities.Enrollment;
import academiadev.domain.entities.Student;

import java.util.ArrayList;
import java.util.List;

public class EnrollmentRepositoryEmMemoria implements EnrollmentRepository {

    private final List<Enrollment> enrollments = new ArrayList<>();

    @Override
    public void save(Enrollment enrollment) {
        if (!enrollments.contains(enrollment)) {
            enrollments.add(enrollment);
        }
    }

    @Override
    public List<Enrollment> findByStudent(Student student) {
        return enrollments.stream()
                .filter(enrollment -> enrollment.belongsTo(student))
                .toList();
    }

    @Override
    public List<Enrollment> findAll() {
        return new ArrayList<>(enrollments);
    }
}
