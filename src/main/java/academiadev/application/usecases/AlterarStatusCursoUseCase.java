package academiadev.application.usecases;

import academiadev.application.repositories.CourseRepository;
import academiadev.application.repositories.UserRepository;
import academiadev.domain.entities.Course;
import academiadev.domain.enums.CourseStatus;

public class AlterarStatusCursoUseCase {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    public AlterarStatusCursoUseCase(UserRepository userRepository, CourseRepository courseRepository) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
    }

    public Course execute(String adminEmail, String courseTitle, CourseStatus newStatus) {
        Buscas.usuario(userRepository, adminEmail).ensureIsAdmin("ativar ou inativar cursos");
        Course course = Buscas.curso(courseRepository, courseTitle);
        course.changeStatus(newStatus);
        courseRepository.save(course);
        return course;
    }
}
