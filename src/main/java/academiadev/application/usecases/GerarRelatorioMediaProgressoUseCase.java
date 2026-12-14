package academiadev.application.usecases;

import academiadev.application.repositories.EnrollmentRepository;
import academiadev.domain.entities.Enrollment;

public class GerarRelatorioMediaProgressoUseCase {

    private final EnrollmentRepository enrollmentRepository;

    public GerarRelatorioMediaProgressoUseCase(EnrollmentRepository enrollmentRepository) {
        this.enrollmentRepository = enrollmentRepository;
    }

    public double execute() {
        return enrollmentRepository.findAll().stream()
                .filter(Enrollment::isActive)
                .mapToInt(Enrollment::getProgress)
                .average()
                .orElse(0.0);
    }
}
