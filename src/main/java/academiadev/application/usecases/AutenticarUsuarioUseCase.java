package academiadev.application.usecases;

import academiadev.application.repositories.UserRepository;
import academiadev.domain.entities.User;

public class AutenticarUsuarioUseCase {

    private final UserRepository userRepository;

    public AutenticarUsuarioUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User execute(String email) {
        return Buscas.usuario(userRepository, email);
    }
}
