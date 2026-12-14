package academiadev.application.usecases;

import academiadev.application.repositories.EnrollmentRepository;
import academiadev.domain.entities.Enrollment;
import academiadev.domain.entities.Student;

import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class GerarRelatorioAlunoComMaisMatriculasUseCase {

    private final EnrollmentRepository enrollmentRepository;

    public GerarRelatorioAlunoComMaisMatriculasUseCase(EnrollmentRepository enrollmentRepository) {
        this.enrollmentRepository = enrollmentRepository;
    }

    public Optional<Student> execute() {
        Comparator<Map.Entry<Student, Long>> maisMatriculasEDepoisOrdemAlfabetica = Map.Entry.<Student, Long>comparingByValue()
                .thenComparing(entry -> entry.getKey().getName(), OrdemAlfabetica.PT_BR.reversed());

        return enrollmentRepository.findAll().stream()
                .filter(Enrollment::isActive)
                .collect(Collectors.groupingBy(Enrollment::getStudent, Collectors.counting()))
                .entrySet().stream()
                .max(maisMatriculasEDepoisOrdemAlfabetica)
                .map(Map.Entry::getKey);
    }
}
