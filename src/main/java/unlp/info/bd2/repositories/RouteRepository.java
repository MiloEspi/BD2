package unlp.info.bd2.repositories;

import org.springframework.data.repository.CrudRepository;
import unlp.info.bd2.model.Route;

import unlp.info.bd2.model.Stop;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface RouteRepository extends CrudRepository<Route, Long> {
    
    // Consulta 5
    // Cuando filtramos por un atributo que es una colección (List<Stop> stops), 
    // se pone el nombre de la colección en el método y se le agrega 'Containing'
    List<Route> findByStopsContaining(Stop stop);

    // la orientacion a objetos nos otorga el poder de aplicar directamente funciones
    // del lenguaje  (SIZE en este caso) y no dependemos de funciones SQL
    // al menos en esta instancia
    @Query("SELECT MAX(SIZE(r.stops)) FROM Route r")
    Long findMaxStopOfRoutes();

    // Consulta 7
    // Otra virtud de la orientación a objetos en JPQL: podemos hacer SELECT de 
    // objetos completos (como 'r' o 'p.route') y compararlos directamente con NOT IN,
    // delegando en Hibernate la tarea de comparar por sus IDs por detrás.
    @Query("SELECT r FROM Route r WHERE r NOT IN (SELECT p.route FROM Purchase p)")
    List<Route> findRoutesNotSell();


    @Query("SELECT p.route FROM Purchase p JOIN p.review rev GROUP BY p.route ORDER BY AVG(rev.rating) DESC")
    List<Route> findRoutesWithBetterReview(org.springframework.data.domain.Pageable pageable);

    List<Route> findByPriceLessThan(float price);
}
