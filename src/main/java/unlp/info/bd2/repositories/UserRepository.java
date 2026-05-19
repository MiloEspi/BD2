package unlp.info.bd2.repositories;

import org.springframework.data.repository.CrudRepository;
import unlp.info.bd2.model.User;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface UserRepository extends CrudRepository<User, Long> {
    
    // Consulta 2
    @Query("SELECT u FROM User u JOIN u.purchaseList p GROUP BY u HAVING SUM(p.totalPrice) > :amount")
    List<User> findUsersSpendingMoreThan(@Param("amount") float amount);

    @Query ("SELECT DISTINCT tg FROM Purchase p JOIN p.review rev JOIN p.route r JOIN r.tourGuideList tg WHERE rev.rating = 1")
    List<TourGuideUser> getTourGuidesWithRating1();

    java.util.Optional<User> findByUsername(String username);
}

