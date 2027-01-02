package com.serhiimanyk.backend.dto.response;

import com.serhiimanyk.backend.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import com.serhiimanyk.backend.enums.Gender;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class AuthResponse {

    private Long id;

    private String firstName;

    private String lastName;

    private String email;

    private Role role;

    private String phoneNumber;

    private Gender gender;

    private LocalDate dateOfBirth;
}
