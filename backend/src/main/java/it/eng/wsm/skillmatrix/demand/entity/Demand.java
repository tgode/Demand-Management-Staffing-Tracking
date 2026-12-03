package it.eng.wsm.skillmatrix.demand.entity;

import it.eng.wsm.skillmatrix.entity.Skill;
import it.eng.wsm.skillmatrix.entity.User;
import it.eng.wsm.skillmatrix.workforce.entity.Project;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "demand")
@Getter
@Setter
public class Demand {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "requester_name", nullable = false, length = 255)
    private String requesterName;
    @Column(name = "requester_email", length = 255)
    private String requesterEmail;
    @Column(name = "delivery_lead", nullable = false, length = 255)
    private String deliveryLead;
    @Column(name = "requested_date", nullable = false)
    private LocalDate requestedDate;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "registered_by", nullable = false)
    private User registeredBy;
    @Column(name = "required_role", nullable = false, length = 255)
    private String requiredRole;
    @Column(name = "required_seniority", nullable = false, length = 50)
    private String requiredSeniority;
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;
    @Column(name = "number_of_resources", nullable = false)
    private int numberOfResources;
    @Column(name = "request_source", nullable = false, length = 50)
    private String requestSource;
    @Column(nullable = false, length = 30)
    private String status = "DRAFT";
    @Column(columnDefinition = "TEXT")
    private String notes;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "demand_skill",
            joinColumns = @JoinColumn(name = "demand_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id"))
    private Set<Skill> skills = new LinkedHashSet<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @CreationTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PreUpdate
    void updateTimestamp() {
        updatedAt = Instant.now();
    }
}
