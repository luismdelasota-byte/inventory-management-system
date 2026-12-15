package com.inventory.modules.users.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CreateUserRequestDtoTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void acceptsValidUserData() {
        CreateUserRequestDto request = validRequest();

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void rejectsInvalidNameUsernameEmailAndPassword() {
        CreateUserRequestDto request = validRequest();
        request.setName("Juan Perez");
        request.setUsername("JUAN PEREZ");
        request.setEmail("juanñ@example.com");
        request.setPassword("password1!");

        Set<ConstraintViolation<CreateUserRequestDto>> violations = validator.validate(request);

        assertThat(violations)
                .extracting(ConstraintViolation::getPropertyPath)
                .extracting(Object::toString)
                .containsExactlyInAnyOrder("name", "username", "email", "password");
    }

    private CreateUserRequestDto validRequest() {
        return new CreateUserRequestDto(
                "JUAN PEREZ",
                "JUANPEREZ",
                "juan.perez-1_test@example.com",
                "Password1!",
                "ADMIN");
    }
}
