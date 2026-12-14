package academiadev.application.usecases;

import academiadev.application.repositories.CourseRepository;
import academiadev.domain.entities.Course;
import academiadev.domain.enums.DifficultyLevel;

import java.util.Comparator;
import java.util.List;

public class GerarRelatorioCursosPorNivelUseCase {

    private final CourseRepository courseRepository;

    public GerarRelatorioCursosPorNivelUseCase(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public List<Course> execute(DifficultyLevel level) {
        return courseRepository.findAll().stream()
                .filter(course -> course.getDifficultyLevel() == level)
                .sorted(Comparator.comparing(Course::getTitle, OrdemAlfabetica.PT_BR))
                .toList();
    }
}
