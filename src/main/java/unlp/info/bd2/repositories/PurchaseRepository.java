package unlp.info.bd2.repositories;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import unlp.info.bd2.model.Purchase;
import unlp.info.bd2.model.Route;
import java.util.List;

@Repository
public class PurchaseRepository {

    @Autowired
    private SessionFactory sessionFactory;

    public void save(Purchase purchase) {
        sessionFactory.getCurrentSession().persist(purchase);
    }

    public Purchase findById(Long id) {
        return sessionFactory.getCurrentSession().get(Purchase.class, id);
    }

    public List<Purchase> findAll() {
        return sessionFactory.getCurrentSession().createQuery("from Purchase", Purchase.class).getResultList();
    }

    public void delete(Purchase purchase) {
        sessionFactory.getCurrentSession().remove(purchase);
    }

    public boolean hasPurchases(Route route) {
        String hql = "SELECT count(p) FROM Purchase p WHERE p.route = :laRutaDelParametro";
        Long cantidad = sessionFactory.getCurrentSession()
                .createQuery(hql, Long.class)
                .setParameter("laRutaDelParametro", route)
                .uniqueResult();
        return cantidad > 0;
    }
}
