package com.inventory.modules.users.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequestDto {

    @NotBlank(message = "El nombre completo es obligatorio")
    @Size(max = 150, message = "El nombre completo no puede superar 150 caracteres")
    @Pattern(regexp = "^[\\p{Lu} ]+$", message = "El nombre completo solo puede contener letras y espacios en mayúsculas")
    private String name;

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(max = 100, message = "El nombre de usuario no puede superar 100 caracteres")
    @Pattern(regexp = "^\\p{Lu}+$", message = "El nombre de usuario solo puede contener letras en mayúsculas, sin espacios")
    private String username;

    @NotBlank(message = "El correo electrónico es obligatorio")
    @Pattern(
            regexp = "^[A-Za-z0-9._-]+@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$",
            message = "El correo electrónico debe ser válido y no contener espacios, tildes ni símbolos especiales")
    @Size(max = 255, message = "El correo electrónico no puede superar 255 caracteres")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, max = 100, message = "La contraseña debe tener entre 6 y 100 caracteres")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).+$",
            message = "La contraseña debe incluir mayúscula, minúscula, número y símbolo")
    private String password;

    @NotBlank(message = "El rol es obligatorio")
    private String role;
}
