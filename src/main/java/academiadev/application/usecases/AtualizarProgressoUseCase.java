package academiadev.application.usecases;

import academiadev.application.repositories.CourseRepository;
import academiadev.application.repositories.EnrollmentRepository;
import academiadev.application.repositories.UserRepository;
import academiadev.domain.entities.Course;
import academiadev.domain.entities.Enrollment;
import academiadev.domain.entities.Student;

public class AtualizarProgressoUseCase {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public AtualizarProgressoUseCase(UserRepository userRepository, CourseRepository courseRepository,
                                     EnrollmentRepository enrollmentRepository) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public Enrollment execute(String studentEmail, String courseTitle, int progress) {
        Student student = Buscas.aluno(userRepository, studentEmail);
        Course course = Buscas.curso(courseRepository, courseTitle);
        Enrollment enrollment = Buscas.matriculaAtiva(enrollmentRepository, student, course);
        enrollment.updateProgress(progress);
        enrollmentRepository.save(enrollment);
        return enrollment;
    }
}
