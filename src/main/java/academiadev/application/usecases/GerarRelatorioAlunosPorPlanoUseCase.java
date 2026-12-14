package academiadev.application.usecases;

import academiadev.application.repositories.UserRepository;
import academiadev.domain.entities.Student;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class GerarRelatorioAlunosPorPlanoUseCase {

    private final UserRepository userRepository;

    public GerarRelatorioAlunosPorPlanoUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Map<String, List<Student>> execute() {
        return userRepository.findAll().stream()
                .filter(Student.class::isInstance)
                .map(Student.class::cast)
                .sorted(Comparator.comparing(Student::getName, OrdemAlfabetica.PT_BR))
                .collect(Collectors.groupingBy(student -> student.getSubscriptionPlan().getName(),
                        TreeMap::new, Collectors.toList()));
    }
}
