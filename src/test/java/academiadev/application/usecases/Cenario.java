package academiadev.application.usecases;

import academiadev.application.fakes.CourseRepositoryFake;
import academiadev.application.fakes.EnrollmentRepositoryFake;
import academiadev.application.fakes.SupportTicketQueueFake;
import academiadev.application.fakes.UserRepositoryFake;
import academiadev.domain.entities.Admin;
import academiadev.domain.entities.BasicPlan;
import academiadev.domain.entities.Course;
import academiadev.domain.entities.Enrollment;
import academiadev.domain.entities.PremiumPlan;
import academiadev.domain.entities.Student;
import academiadev.domain.enums.CourseStatus;
import academiadev.domain.enums.DifficultyLevel;

import java.util.List;

class Cenario {

    final CourseRepositoryFake courses = new CourseRepositoryFake();
    final UserRepositoryFake users = new UserRepositoryFake();
    final EnrollmentRepositoryFake enrollments = new EnrollmentRepositoryFake();
    final SupportTicketQueueFake tickets = new SupportTicketQueueFake();

    final Admin admin = new Admin("Guilherme Costa", "admin@academiadev.com");
    final Student joao = new Student("João Silva", "joao@email.com", new BasicPlan());
    final Student maria = new Student("Maria Santos", "maria@email.com", new PremiumPlan());

    final Course java = curso("Java Básico", "Ana Souza", DifficultyLevel.BEGINNER, CourseStatus.ACTIVE);
    final Course poo = curso("POO com Java", "Ana Souza", DifficultyLevel.BEGINNER, CourseStatus.ACTIVE);
    final Course sql = curso("Banco de Dados SQL", "Paula Reis", DifficultyLevel.BEGINNER, CourseStatus.ACTIVE);
    final Course apis = curso("APIs REST com Spring Boot", "Carlos Lima", DifficultyLevel.INTERMEDIATE, CourseStatus.ACTIVE);
    final Course docker = curso("Docker e Kubernetes", "Bruno Alves", DifficultyLevel.INTERMEDIATE, CourseStatus.INACTIVE);
    final Course micro = curso("Microsserviços na Prática", "Carlos Lima", DifficultyLevel.ADVANCED, CourseStatus.ACTIVE);

    Cenario() {
        List.of(java, poo, sql, apis, docker, micro).forEach(courses::save);
        List.of(admin, joao, maria).forEach(users::save);
        courses.saves = 0;
        users.saves = 0;
    }

    static Course curso(String title, String instructor, DifficultyLevel level, CourseStatus status) {
        return new Course(title, "Descrição de " + title, instructor, 20, level, status);
    }

    Enrollment matricular(Student student, Course course, int progress) {
        Enrollment enrollment = student.enrollIn(course, enrollments.findByStudent(student));
        enrollment.updateProgress(progress);
        enrollments.save(enrollment);
        enrollments.saves = 0;
        return enrollment;
    }
}
