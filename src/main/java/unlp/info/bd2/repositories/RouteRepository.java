package unlp.info.bd2.repositories;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import unlp.info.bd2.model.Route;
import java.util.List;

@Repository
public class RouteRepository {

    @Autowired
    private SessionFactory sessionFactory;

    public void save(Route route) {
        sessionFactory.getCurrentSession().persist(route);
    }

    public Route findById(Long id) {
        return sessionFactory.getCurrentSession().get(Route.class, id);
    }

    public List<Route> findAll() {
        return sessionFactory.getCurrentSession().createQuery("from Route", Route.class).getResultList();
    }

    public void delete(Route route) {
        sessionFactory.getCurrentSession().remove(route);
    }
}
