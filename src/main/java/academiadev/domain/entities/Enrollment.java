package academiadev.domain.entities;

import academiadev.domain.exceptions.EnrollmentException;

public class Enrollment {

    public static final int MIN_PROGRESS = 0;
    public static final int MAX_PROGRESS = 100;

    private final Student student;
    private final Course course;
    private int progress;
    private boolean active;

    Enrollment(Student student, Course course) {
        this.student = student;
        this.course = course;
        this.progress = MIN_PROGRESS;
        this.active = true;
    }

    public void updateProgress(int newProgress) {
        if (!active) {
            throw new EnrollmentException("A matrícula em '" + course.getTitle() + "' foi cancelada e não aceita progresso.");
        }
        if (newProgress < MIN_PROGRESS || newProgress > MAX_PROGRESS) {
            throw new EnrollmentException("O progresso deve ficar entre " + MIN_PROGRESS + " e " + MAX_PROGRESS + "%.");
        }
        this.progress = newProgress;
    }

    public void cancel() {
        if (!active) {
            throw new EnrollmentException("A matrícula em '" + course.getTitle() + "' já estava cancelada.");
        }
        this.active = false;
    }

    public boolean isCompleted() {
        return progress == MAX_PROGRESS;
    }

    public boolean belongsTo(Student other) {
        return student.equals(other);
    }

    public boolean isFor(Course other) {
        return course.equals(other);
    }

    public Student getStudent() {
        return student;
    }

    public Course getCourse() {
        return course;
    }

    public int getProgress() {
        return progress;
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public String toString() {
        return course.getTitle() + " (" + progress + "%)";
    }
}
