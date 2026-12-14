package academiadev.application.usecases;

import academiadev.application.repositories.UserRepository;
import academiadev.domain.entities.User;
import academiadev.domain.exceptions.BusinessException;

public class CadastrarUsuarioUseCase {

    private final UserRepository userRepository;

    public CadastrarUsuarioUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User execute(User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new BusinessException("Já existe um usuário com o e-mail '" + user.getEmail() + "'.");
        }
        userRepository.save(user);
        return user;
    }
}
