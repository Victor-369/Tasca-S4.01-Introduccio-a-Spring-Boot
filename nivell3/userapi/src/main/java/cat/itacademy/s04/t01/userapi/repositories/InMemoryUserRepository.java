package cat.itacademy.s04.t01.userapi.repositories;

import cat.itacademy.s04.t01.userapi.models.User;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class InMemoryUserRepository implements UserRepository {
    private final List<User> users;

    public InMemoryUserRepository() {
        this.users = new ArrayList<>();
    }

    @Override
    public User save(User user) {
        this.users.add(user);

        return user;
    }

    @Override
    public List<User> findAll() {
        return List.copyOf(this.users);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return this.users.stream()
                .filter(user -> user.id().equals(id))
                .findFirst();
    }

    @Override
    public List<User> searchByName(String name) {
        String searchTerm = name.toLowerCase(Locale.ROOT);

        return this.users.stream()
                .filter(user -> user.name().toLowerCase(Locale.ROOT).contains(searchTerm))
                .toList();
    }

    @Override
    public boolean existsByEmail(String email) {
        return this.users.stream()
                .anyMatch(user -> user.email().equalsIgnoreCase(email));
    }
}
