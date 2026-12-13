package cat.itacademy.s04.t01.userapi.models;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public record User(UUID id, String name, String email) {
    public User {
        Objects.requireNonNull(id, "id must not be null");

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("email must not be blank");
        }

        email = email.strip().toLowerCase(Locale.ROOT);
    }
}
