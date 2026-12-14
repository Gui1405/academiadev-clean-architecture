package academiadev.application.usecases;

import academiadev.application.repositories.EnrollmentRepository;
import academiadev.domain.entities.Enrollment;

import java.util.List;

public class ListarMatriculasUseCase {

    private final EnrollmentRepository enrollmentRepository;

    public ListarMatriculasUseCase(EnrollmentRepository enrollmentRepository) {
        this.enrollmentRepository = enrollmentRepository;
    }

    public List<Enrollment> execute() {
        return enrollmentRepository.findAll().stream()
                .filter(Enrollment::isActive)
                .toList();
    }
}
