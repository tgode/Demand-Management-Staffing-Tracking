package it.eng.wsm.skillmatrix.demand.entity;

import it.eng.wsm.skillmatrix.entity.User;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "demand_status_history")
@Getter
@Setter
public class DemandStatusHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "demand_id", nullable = false)
    private Demand demand;
    @Column(name = "old_status", length = 30)
    private String oldStatus;
    @Column(name = "new_status", nullable = false, length = 30)
    private String newStatus;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "changed_by", nullable = false)
    private User changedBy;
    @CreationTimestamp
    @Column(name = "changed_at", nullable = false, updatable = false)
    private Instant changedAt;
    @Column(columnDefinition = "TEXT")
    private String reason;
}
