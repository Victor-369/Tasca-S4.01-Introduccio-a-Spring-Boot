package cat.itacademy.s04.t01.userapi.repositories;

import cat.itacademy.s04.t01.userapi.models.User;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryUserRepositoryTest {
    private final InMemoryUserRepository repository = new InMemoryUserRepository();

    private User saveUser(String name, String email) {
        return repository.save(new User(UUID.randomUUID(), name, email));
    }

    @Test
    void save_givenValidUser_returnsSameUser() {
        User user = new User(UUID.randomUUID(), "John", "john@example.com");

        assertEquals(user, repository.save(user));
    }

    @Test
    void findAll_whenNoUsersExist_returnsEmptyList() {
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void findAll_whenUsersExist_returnsAllUsers() {
        User john = saveUser("John", "john@example.com");
        User ada = saveUser("Ada", "ada@example.com");

        assertEquals(List.of(john, ada), repository.findAll());
    }

    @Test
    void findAll_whenReturnedListIsModified_throwsUnsupportedOperationException() {
        saveUser("John", "john@example.com");
        List<User> users = repository.findAll();

        assertThrows(UnsupportedOperationException.class, users::clear);
    }

    @Test
    void findById_whenUserExists_returnsUser() {
        User john = saveUser("John", "john@example.com");

        assertEquals(john, repository.findById(john.id()).orElseThrow());
    }

    @Test
    void findById_whenUserDoesNotExist_returnsEmptyOptional() {
        saveUser("John", "john@example.com");

        assertTrue(repository.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    void searchByName_givenPartialNameInDifferentCase_returnsMatchingUsers() {
        User john = saveUser("John", "john@example.com");
        saveUser("Ada", "ada@example.com");

        assertEquals(List.of(john), repository.searchByName("JO"));
    }

    @Test
    void searchByName_givenNameWithNoMatches_returnsEmptyList() {
        saveUser("John", "john@example.com");

        assertTrue(repository.searchByName("xyz").isEmpty());
    }

    @Test
    void existsByEmail_whenEmailExists_returnsTrue() {
        saveUser("John", "john@example.com");

        assertTrue(repository.existsByEmail("john@example.com"));
    }

    @Test
    void existsByEmail_givenEmailInDifferentCase_returnsTrue() {
        saveUser("John", "john@example.com");

        assertTrue(repository.existsByEmail("JOHN@Example.com"));
    }

    @Test
    void existsByEmail_whenEmailDoesNotExist_returnsFalse() {
        saveUser("John", "john@example.com");

        assertFalse(repository.existsByEmail("ada@example.com"));
    }
}
