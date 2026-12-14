package academiadev.infrastructure.persistence;

import academiadev.application.repositories.UserRepository;
import academiadev.domain.entities.User;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class UserRepositoryEmMemoria implements UserRepository {

    private final Map<String, User> usersByEmail = new LinkedHashMap<>();

    @Override
    public void save(User user) {
        usersByEmail.put(user.getEmail(), user);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return Optional.ofNullable(usersByEmail.get(email));
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(usersByEmail.values());
    }
}
