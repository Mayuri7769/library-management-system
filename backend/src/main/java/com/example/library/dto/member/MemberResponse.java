package com.example.library.dto.member;

import com.example.library.domain.enums.MemberStatus;
import java.time.OffsetDateTime;

public record MemberResponse(
        Long id,
        String name,
        String email,
        MemberStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
