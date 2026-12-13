package cat.itacademy.s04.t01.userapi.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateUserDto(
        @NotBlank String name,
        @NotBlank @Email String email) { }
