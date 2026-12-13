package cat.itacademy.s04.t01.userapi.services;

import cat.itacademy.s04.t01.userapi.models.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserService {
    User createUser(String name, String email);

    /**
     * Returns every user when {@code name} is null or blank; otherwise, the users
     * whose name contains it, ignoring case.
     */
    List<User> findUsers(String name);

    Optional<User> findById(UUID id);
}
