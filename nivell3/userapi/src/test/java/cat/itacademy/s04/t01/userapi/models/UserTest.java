package cat.itacademy.s04.t01.userapi.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.UUID;

public class UserTest {
    @Test
    void constructor_givenNullEmail_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new User(UUID.randomUUID(), "Ada", null));
    }

    @Test
    void constructor_givenBlankEmail_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new User(UUID.randomUUID(), "Ada", "   "));
    }
}
