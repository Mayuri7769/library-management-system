package com.example.library.dto.member;

import com.example.library.domain.enums.MemberStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MemberRequest(
        @NotBlank @Size(max = 140) String name,
        @NotBlank @Email @Size(max = 180) String email,
        MemberStatus status
) {
}
