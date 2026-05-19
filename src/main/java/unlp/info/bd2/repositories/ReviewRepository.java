package unlp.info.bd2.repositories;

import org.springframework.data.repository.CrudRepository;
import unlp.info.bd2.model.Review;

public interface ReviewRepository extends CrudRepository<Review, Long> {
    // Los métodos de consulta específicos se implementarán en el TP2
}
