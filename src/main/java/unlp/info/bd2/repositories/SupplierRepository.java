package unlp.info.bd2.repositories;

import org.springframework.data.repository.CrudRepository;
import unlp.info.bd2.model.Supplier;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface SupplierRepository extends CrudRepository<Supplier, Long> {
    
    // Consulta 3
    @Query("SELECT s.supplier FROM Service s JOIN s.itemServiceList i JOIN i.purchase p GROUP BY s.supplier ORDER BY COUNT(p) DESC")
    List<Supplier> findTopNSuppliersInPurchases(Pageable pageable);

    java.util.Optional<Supplier> findByAuthorizationNumber(String authorizationNumber);
}
