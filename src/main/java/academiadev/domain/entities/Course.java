package academiadev.domain.entities;

import academiadev.domain.enums.CourseStatus;
import academiadev.domain.enums.DifficultyLevel;
import academiadev.domain.exceptions.BusinessException;

public class Course {

    private final String title;
    private final String description;
    private final String instructorName;
    private final int durationInHours;
    private final DifficultyLevel difficultyLevel;
    private CourseStatus status;

    public Course(String title, String description, String instructorName, int durationInHours,
                  DifficultyLevel difficultyLevel, CourseStatus status) {
        this.title = Validation.requireText(title, "O curso precisa de um título.");
        this.description = Validation.requireText(description, "O curso precisa de uma descrição.");
        this.instructorName = Validation.requireText(instructorName, "O curso precisa do nome do instrutor.");
        if (durationInHours <= 0) {
            throw new BusinessException("A carga horária do curso deve ser maior que zero.");
        }
        this.durationInHours = durationInHours;
        this.difficultyLevel = Validation.requireNonNull(difficultyLevel, "O curso precisa de um nível de dificuldade.");
        this.status = Validation.requireNonNull(status, "O curso precisa de um status.");
    }

    public boolean isActive() {
        return status == CourseStatus.ACTIVE;
    }

    public void changeStatus(CourseStatus newStatus) {
        Validation.requireNonNull(newStatus, "Informe o novo status do curso.");
        if (newStatus == status) {
            throw new BusinessException("O curso '" + title + "' já está " + newStatus + ".");
        }
        this.status = newStatus;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public int getDurationInHours() {
        return durationInHours;
    }

    public DifficultyLevel getDifficultyLevel() {
        return difficultyLevel;
    }

    public CourseStatus getStatus() {
        return status;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Course course && title.equals(course.title);
    }

    @Override
    public int hashCode() {
        return title.hashCode();
    }

    @Override
    public String toString() {
        return title;
    }
}
