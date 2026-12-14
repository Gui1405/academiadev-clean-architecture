package academiadev.application.usecases;

import academiadev.application.repositories.CourseRepository;
import academiadev.domain.entities.Course;

import java.util.Comparator;
import java.util.List;

public class ListarCursosUseCase {

    private final CourseRepository courseRepository;

    public ListarCursosUseCase(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public List<Course> execute() {
        return courseRepository.findAll().stream()
                .sorted(Comparator.comparing(Course::getTitle, OrdemAlfabetica.PT_BR))
                .toList();
    }
}
