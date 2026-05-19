package unlp.info.bd2.repositories;

import org.springframework.data.repository.CrudRepository;
import unlp.info.bd2.model.Purchase;
import java.util.Date;
import java.util.List;

public interface PurchaseRepository extends CrudRepository<Purchase, Long> {
    
    // Consulta 1
    List<Purchase> findByUserUsername(String username);

    // Consulta 4
    long countByDateBetween(Date start, Date end);

    java.util.Optional<Purchase> findByCode(String code);
}
