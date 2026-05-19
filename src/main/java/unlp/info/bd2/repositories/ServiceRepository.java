package unlp.info.bd2.repositories;

import org.springframework.data.repository.CrudRepository;
import unlp.info.bd2.model.Service;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface ServiceRepository extends CrudRepository<Service, Long> {

    @Query("SELECT i.service FROM ItemService i GROUP BY i.service ORDER BY SUM (i.quantity)DESC")
    List<Service> findMostDemandedService(Pageable pageable);

    java.util.Optional<Service> findByNameAndSupplierId(String name, Long id);
}

