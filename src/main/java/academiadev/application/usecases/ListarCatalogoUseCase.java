package academiadev.application.usecases;

import academiadev.application.repositories.CourseRepository;
import academiadev.domain.entities.Course;

import java.util.Comparator;
import java.util.List;

public class ListarCatalogoUseCase {

    private final CourseRepository courseRepository;

    public ListarCatalogoUseCase(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public List<Course> execute() {
        return courseRepository.findAll().stream()
                .filter(Course::isActive)
                .sorted(Comparator.comparing(Course::getTitle, OrdemAlfabetica.PT_BR))
                .toList();
    }
}
