package com.example.demo.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Controller e @Valid thakay ei niyom vangle 400 jay, service porjonto ashe na.
public record UserRequest(

        @NotBlank(message = "name is required")
        @Size(max = 100, message = "name can be at most 100 characters")
        String name,

        // DB column e max 255 okkhor dhore. Beshi hole save er somoy 500 error hoto.
        @NotBlank(message = "email is required")
        @Email(message = "email is not valid")
        @Size(max = 255, message = "email can be at most 255 characters")
        String email) {
}
