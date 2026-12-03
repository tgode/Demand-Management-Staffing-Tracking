package it.eng.wsm.skillmatrix.demand.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record DemandResponse(
        UUID id, UUID projectId, String projectName, String requesterName,
        String requesterEmail, String deliveryLead, LocalDate requestedDate,
        UUID registeredById, String requiredRole, String requiredSeniority,
        LocalDate startDate, LocalDate endDate, int numberOfResources,
        String requestSource, String status, String notes, List<DemandSkill> skills,
        Instant createdAt, Instant updatedAt) {
    public record DemandSkill(UUID id, String name) {}
}
