package unlp.info.bd2.repositories;

import org.springframework.data.repository.CrudRepository;
import unlp.info.bd2.model.ItemService;

public interface ItemServiceRepository extends CrudRepository<ItemService, Long> {
    // Los métodos de consulta específicos se implementarán en el TP2
}
