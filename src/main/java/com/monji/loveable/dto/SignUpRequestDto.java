package com.monji.loveable.dto;

import com.monji.loveable.enums.UserRole;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.validator.constraints.Length;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignUpRequestDto {
    @NotBlank(message = "Username cannot be empty")
    @Length(max = 100, min = 3, message = "Username must be be 3 to 100 characters long")
    private String username;

    @NotBlank(message = "Name cannot be empty")
    @Length(max = 100, min = 3, message = "Username must be be 3 to 100 characters long")
    private String name;

    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Please enter a valid email")
    private String email;

    @NotBlank(message = "Password cannot be empty")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])\\S{8,15}$",
            message = "Password must be 8-15 characters with an uppercase letter, a lowercase letter, a number and a special character, and no spaces")
    private String password;

    @NotBlank(message = "Phone Number cannot be empty")
    @Pattern(regexp = "^[6-9]\\d{9}$",
    message = "Enter a valid 10-digit mobile number")
    private String phoneNumber;

}
