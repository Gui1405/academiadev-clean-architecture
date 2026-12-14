package academiadev.application.usecases;

import academiadev.application.repositories.CourseRepository;
import academiadev.domain.entities.Course;
import academiadev.domain.exceptions.BusinessException;

public class CadastrarCursoUseCase {

    private final CourseRepository courseRepository;

    public CadastrarCursoUseCase(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public Course execute(Course course) {
        if (courseRepository.findByTitle(course.getTitle()).isPresent()) {
            throw new BusinessException("Já existe um curso com o título '" + course.getTitle() + "'.");
        }
        courseRepository.save(course);
        return course;
    }
}
