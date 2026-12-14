package academiadev.application.usecases;

import academiadev.application.repositories.UserRepository;
import academiadev.domain.entities.Student;

import java.util.Comparator;
import java.util.List;

public class ListarAlunosUseCase {

    private final UserRepository userRepository;

    public ListarAlunosUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<Student> execute() {
        return userRepository.findAll().stream()
                .filter(Student.class::isInstance)
                .map(Student.class::cast)
                .sorted(Comparator.comparing(Student::getName, OrdemAlfabetica.PT_BR))
                .toList();
    }
}
