package it.eng.wsm.skillmatrix.demand.service;

import it.eng.wsm.skillmatrix.demand.dto.DemandRequest;
import it.eng.wsm.skillmatrix.demand.dto.DemandResponse;
import it.eng.wsm.skillmatrix.demand.entity.Demand;
import it.eng.wsm.skillmatrix.demand.entity.DemandStatusHistory;
import it.eng.wsm.skillmatrix.demand.mapper.DemandMapper;
import it.eng.wsm.skillmatrix.demand.repository.DemandRepository;
import it.eng.wsm.skillmatrix.demand.repository.DemandStatusHistoryRepository;
import it.eng.wsm.skillmatrix.entity.Skill;
import it.eng.wsm.skillmatrix.entity.User;
import it.eng.wsm.skillmatrix.enums.AuditAction;
import it.eng.wsm.skillmatrix.enums.SkillStatus;
import it.eng.wsm.skillmatrix.exception.ResourceNotFoundException;
import it.eng.wsm.skillmatrix.repository.SkillRepository;
import it.eng.wsm.skillmatrix.service.AuditService;
import it.eng.wsm.skillmatrix.workforce.entity.Project;
import it.eng.wsm.skillmatrix.workforce.enums.ProjectStatus;
import it.eng.wsm.skillmatrix.workforce.repository.ProjectRepository;
import it.eng.wsm.skillmatrix.workforce.service.WorkforceSecuritySupport;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DemandService {
    private final DemandRepository demandRepository;
    private final DemandStatusHistoryRepository historyRepository;
    private final ProjectRepository projectRepository;
    private final SkillRepository skillRepository;
    private final WorkforceSecuritySupport security;
    private final DemandMapper mapper;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public Page<DemandResponse> list(Pageable pageable) {
        security.assertWorkforceCatalogWrite(security.resolveCurrentUser());
        if (pageable.getPageSize() > 100) {
            throw new IllegalArgumentException("Page size must not exceed 100");
        }
        return demandRepository.findAll(pageable).map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public DemandResponse get(UUID id) {
        security.assertWorkforceCatalogWrite(security.resolveCurrentUser());
        return mapper.toResponse(demandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Demand not found: " + id)));
    }

    public DemandResponse create(DemandRequest request) {
        User user = security.resolveCurrentUser();
        security.assertWorkforceCatalogWrite(user);
        if (request.startDate().isAfter(request.endDate())) {
            throw new IllegalArgumentException("Start date must be on or before end date");
        }
        Project project = projectRepository.findById(request.projectId())
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + request.projectId()));
        if (project.getStatus() != ProjectStatus.ACTIVE) {
            throw new IllegalArgumentException("Project must be active");
        }
        Set<Skill> skills = new LinkedHashSet<>();
        for (UUID skillId : request.skillIds()) {
            Skill skill = skillRepository.findById(skillId)
                    .orElseThrow(() -> new IllegalArgumentException("Skill not found: " + skillId));
            if (skill.getStatus() != SkillStatus.ACTIVE) {
                throw new IllegalArgumentException("Demand skills must be active: " + skillId);
            }
            skills.add(skill);
        }

        Demand demand = new Demand();
        demand.setProject(project);
        demand.setRequesterName(request.requesterName().trim());
        demand.setRequesterEmail(request.requesterEmail() == null || request.requesterEmail().isBlank()
                ? null : request.requesterEmail().trim());
        demand.setDeliveryLead(request.deliveryLead().trim());
        demand.setRequestedDate(request.requestedDate());
        demand.setRegisteredBy(user);
        demand.setRequiredRole(request.requiredRole().trim());
        demand.setRequiredSeniority(request.requiredSeniority().trim());
        demand.setStartDate(request.startDate());
        demand.setEndDate(request.endDate());
        demand.setNumberOfResources(request.numberOfResources());
        demand.setRequestSource(request.requestSource().trim());
        demand.setNotes(request.notes());
        demand.setSkills(skills);
        Demand saved = demandRepository.save(demand);
        DemandStatusHistory history = new DemandStatusHistory();
        history.setDemand(saved);
        history.setNewStatus(saved.getStatus());
        history.setChangedBy(user);
        historyRepository.save(history);
        DemandResponse response = mapper.toResponse(saved);
        auditService.log("Demand", saved.getId(), AuditAction.CREATE, user, null, response, null);
        return response;
    }
}
