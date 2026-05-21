package com.example.library.dto.audit;

import java.time.OffsetDateTime;

public record AuditLogResponse(
        Long id,
        String action,
        String entityType,
        Long entityId,
        String actor,
        String details,
        OffsetDateTime createdAt
) {
}
