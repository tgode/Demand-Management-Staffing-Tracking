package it.eng.wsm.skillmatrix.demand.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

public record DemandRequest(
        @NotNull UUID projectId,
        @NotBlank @Size(max = 255) String requesterName,
        @Email @Size(max = 255) String requesterEmail,
        @NotBlank @Size(max = 255) String deliveryLead,
        @NotNull LocalDate requestedDate,
        @NotBlank @Size(max = 255) String requiredRole,
        @NotBlank @Size(max = 50) String requiredSeniority,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @NotNull @Min(1) Integer numberOfResources,
        @NotBlank @Size(max = 50) String requestSource,
        String notes,
        @NotEmpty Set<@NotNull UUID> skillIds) {
}
