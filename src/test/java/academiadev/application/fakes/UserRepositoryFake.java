package academiadev.application.fakes;

import academiadev.application.repositories.UserRepository;
import academiadev.domain.entities.User;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class UserRepositoryFake implements UserRepository {

    private final Map<String, User> users = new LinkedHashMap<>();
    public int saves;

    @Override
    public void save(User user) {
        saves++;
        users.put(user.getEmail(), user);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return Optional.ofNullable(users.get(email));
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(users.values());
    }
}
