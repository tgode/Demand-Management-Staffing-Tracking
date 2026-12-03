package it.eng.wsm.skillmatrix.demand.repository;

import it.eng.wsm.skillmatrix.demand.entity.DemandStatusHistory;
import java.util.UUID;
import org.springframework.data.repository.CrudRepository;

public interface DemandStatusHistoryRepository extends CrudRepository<DemandStatusHistory, UUID> {
}
