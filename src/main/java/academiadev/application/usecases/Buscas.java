package academiadev.application.usecases;

import academiadev.application.exceptions.NotFoundException;
import academiadev.application.repositories.CourseRepository;
import academiadev.application.repositories.EnrollmentRepository;
import academiadev.application.repositories.UserRepository;
import academiadev.domain.entities.Course;
import academiadev.domain.entities.Enrollment;
import academiadev.domain.entities.Student;
import academiadev.domain.entities.User;
import academiadev.domain.exceptions.BusinessException;

final class Buscas {

    private Buscas() {
    }

    static User usuario(UserRepository userRepository, String email) {
        return userRepository.findByEmail(User.normalizeEmail(email))
                .orElseThrow(() -> new NotFoundException("Nenhum usuário cadastrado com o e-mail '" + email + "'."));
    }

    static Student aluno(UserRepository userRepository, String email) {
        User user = usuario(userRepository, email);
        if (user instanceof Student student) {
            return student;
        }
        throw new BusinessException(user.getName() + " não é aluno(a) da plataforma.");
    }

    static Course curso(CourseRepository courseRepository, String title) {
        String titulo = title == null ? "" : title.trim();
        return courseRepository.findByTitle(titulo)
                .orElseThrow(() -> new NotFoundException("Curso não encontrado: '" + titulo + "'."));
    }

    static Enrollment matriculaAtiva(EnrollmentRepository enrollmentRepository, Student student, Course course) {
        return enrollmentRepository.findByStudent(student).stream()
                .filter(enrollment -> enrollment.isActive() && enrollment.isFor(course))
                .findFirst()
                .orElseThrow(() -> new NotFoundException(student.getName() + " não tem matrícula ativa no curso '" + course.getTitle() + "'."));
    }
}
