package academiadev.application.repositories;

import academiadev.domain.entities.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    void save(User user);

    Optional<User> findByEmail(String email);

    List<User> findAll();
}
