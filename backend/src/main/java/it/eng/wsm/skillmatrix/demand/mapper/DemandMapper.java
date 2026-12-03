package it.eng.wsm.skillmatrix.demand.mapper;

import it.eng.wsm.skillmatrix.demand.dto.DemandResponse;
import it.eng.wsm.skillmatrix.demand.entity.Demand;
import it.eng.wsm.skillmatrix.entity.Skill;
import java.util.List;
import java.util.Set;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DemandMapper {
    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "projectName", source = "project.name")
    @Mapping(target = "registeredById", source = "registeredBy.id")
    DemandResponse toResponse(Demand demand);

    default List<DemandResponse.DemandSkill> mapSkills(Set<Skill> skills) {
        return skills.stream().map(skill -> new DemandResponse.DemandSkill(skill.getId(), skill.getName())).toList();
    }
}
