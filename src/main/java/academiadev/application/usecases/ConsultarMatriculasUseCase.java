package academiadev.application.usecases;

import academiadev.application.repositories.EnrollmentRepository;
import academiadev.application.repositories.UserRepository;
import academiadev.domain.entities.Enrollment;
import academiadev.domain.entities.Student;

import java.util.List;

public class ConsultarMatriculasUseCase {

    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    public ConsultarMatriculasUseCase(UserRepository userRepository, EnrollmentRepository enrollmentRepository) {
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public List<Enrollment> execute(String studentEmail) {
        Student student = Buscas.aluno(userRepository, studentEmail);
        return enrollmentRepository.findByStudent(student).stream()
                .filter(Enrollment::isActive)
                .toList();
    }
}
