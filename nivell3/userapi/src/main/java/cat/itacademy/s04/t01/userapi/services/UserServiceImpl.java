package cat.itacademy.s04.t01.userapi.services;

import cat.itacademy.s04.t01.userapi.exceptions.EmailAlreadyExistsException;
import cat.itacademy.s04.t01.userapi.models.User;
import cat.itacademy.s04.t01.userapi.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User createUser(String name, String email) {
        User newUser = new User(UUID.randomUUID(), name, email);

        if (userRepository.existsByEmail(newUser.email())) throw new EmailAlreadyExistsException();

        return userRepository.save(newUser);
    }

    @Override
    public List<User> findUsers(String name) {
        if (name == null || name.isBlank()) return userRepository.findAll();

        return userRepository.searchByName(name);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return userRepository.findById(id);
    }
}
