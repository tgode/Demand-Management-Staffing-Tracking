package it.eng.wsm.skillmatrix.demand;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import it.eng.wsm.skillmatrix.demand.dto.DemandRequest;
import it.eng.wsm.skillmatrix.demand.entity.Demand;
import it.eng.wsm.skillmatrix.demand.entity.DemandStatusHistory;
import it.eng.wsm.skillmatrix.demand.mapper.DemandMapper;
import it.eng.wsm.skillmatrix.demand.repository.DemandRepository;
import it.eng.wsm.skillmatrix.demand.repository.DemandStatusHistoryRepository;
import it.eng.wsm.skillmatrix.demand.service.DemandService;
import it.eng.wsm.skillmatrix.entity.Skill;
import it.eng.wsm.skillmatrix.entity.User;
import it.eng.wsm.skillmatrix.enums.SkillStatus;
import it.eng.wsm.skillmatrix.exception.AccessDeniedException;
import it.eng.wsm.skillmatrix.repository.SkillRepository;
import it.eng.wsm.skillmatrix.service.AuditService;
import it.eng.wsm.skillmatrix.workforce.entity.Project;
import it.eng.wsm.skillmatrix.workforce.enums.ProjectStatus;
import it.eng.wsm.skillmatrix.workforce.repository.ProjectRepository;
import it.eng.wsm.skillmatrix.workforce.service.WorkforceSecuritySupport;
import jakarta.validation.Validation;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class DemandServiceTest {
    @Mock DemandRepository demands;
    @Mock DemandStatusHistoryRepository history;
    @Mock ProjectRepository projects;
    @Mock SkillRepository skills;
    @Mock WorkforceSecuritySupport security;
    @Mock DemandMapper mapper;
    @Mock AuditService audit;
    @InjectMocks DemandService service;

    private final UUID projectId = UUID.randomUUID();
    private final UUID skillId = UUID.randomUUID();
    private final LocalDate start = LocalDate.of(2026, 1, 1);
    private final User user = new User();

    private DemandRequest request(LocalDate end, int count) {
        return new DemandRequest(projectId, "Requester", null, "Lead", start, "Developer",
                "Senior", start, end, count, "Client", null, Set.of(skillId));
    }

    @BeforeEach
    void setUp() {
        lenient().when(security.resolveCurrentUser()).thenReturn(user);
    }

    @Test
    void createsDraftWithSkillsHistoryAndAudit() {
        Project project = new Project();
        project.setStatus(ProjectStatus.ACTIVE);
        Skill skill = new Skill();
        skill.setId(skillId);
        skill.setStatus(SkillStatus.ACTIVE);
        when(projects.findById(projectId)).thenReturn(Optional.of(project));
        when(skills.findById(skillId)).thenReturn(Optional.of(skill));
        when(demands.save(any())).thenAnswer(invocation -> {
            Demand demand = invocation.getArgument(0);
            demand.setId(UUID.randomUUID());
            return demand;
        });

        service.create(request(start, 1));

        ArgumentCaptor<Demand> saved = ArgumentCaptor.forClass(Demand.class);
        verify(demands).save(saved.capture());
        assertEquals("DRAFT", saved.getValue().getStatus());
        assertEquals(Set.of(skill), saved.getValue().getSkills());
        assertSame(user, saved.getValue().getRegisteredBy());
        ArgumentCaptor<DemandStatusHistory> entry = ArgumentCaptor.forClass(DemandStatusHistory.class);
        verify(history).save(entry.capture());
        assertNull(entry.getValue().getOldStatus());
        assertEquals("DRAFT", entry.getValue().getNewStatus());
        assertSame(user, entry.getValue().getChangedBy());
        verify(audit).log(eq("Demand"), eq(saved.getValue().getId()), any(), eq(user), isNull(), isNull(), isNull());
    }

    @Test
    void rejectsUnauthorizedUserBeforeSaving() {
        doThrow(new AccessDeniedException("Denied")).when(security).assertWorkforceCatalogWrite(user);
        assertThrows(AccessDeniedException.class, () -> service.create(request(start, 1)));
        verifyNoInteractions(demands, projects, skills, history, audit);
    }

    @Test
    void rejectsPageSizesAboveOneHundred() {
        assertThrows(IllegalArgumentException.class, () -> service.list(PageRequest.of(0, 101)));
        verifyNoInteractions(demands);
    }

    @Test
    void rejectsReversedDates() {
        assertThrows(IllegalArgumentException.class, () -> service.create(request(start.minusDays(1), 1)));
        verifyNoInteractions(demands, projects, skills, history, audit);
    }

    @Test
    void rejectsInactiveProject() {
        Project project = new Project();
        project.setStatus(ProjectStatus.CLOSED);
        when(projects.findById(projectId)).thenReturn(Optional.of(project));
        assertThrows(IllegalArgumentException.class, () -> service.create(request(start, 1)));
        verifyNoInteractions(demands, skills, history, audit);
    }

    @Test
    void rejectsMissingOrInactiveSkill() {
        Project project = new Project();
        project.setStatus(ProjectStatus.ACTIVE);
        when(projects.findById(projectId)).thenReturn(Optional.of(project));
        when(skills.findById(skillId)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.create(request(start, 1)));
        Skill skill = new Skill();
        skill.setStatus(SkillStatus.INACTIVE);
        when(skills.findById(skillId)).thenReturn(Optional.of(skill));
        assertThrows(IllegalArgumentException.class, () -> service.create(request(start, 1)));
        verifyNoInteractions(demands, history, audit);
    }

    @Test
    void requestRejectsZeroResources() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(request(start, 0)).stream()
                    .anyMatch(violation -> violation.getPropertyPath().toString().equals("numberOfResources")));
        }
    }
}
