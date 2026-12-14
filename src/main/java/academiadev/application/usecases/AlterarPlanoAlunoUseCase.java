package academiadev.application.usecases;

import academiadev.application.repositories.UserRepository;
import academiadev.domain.entities.Student;
import academiadev.domain.entities.SubscriptionPlan;

public class AlterarPlanoAlunoUseCase {

    private final UserRepository userRepository;

    public AlterarPlanoAlunoUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Student execute(String adminEmail, String studentEmail, SubscriptionPlan newPlan) {
        Buscas.usuario(userRepository, adminEmail).ensureIsAdmin("alterar o plano de um aluno");
        Student student = Buscas.aluno(userRepository, studentEmail);
        student.changePlan(newPlan);
        userRepository.save(student);
        return student;
    }
}
