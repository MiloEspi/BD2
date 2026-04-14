package unlp.info.bd2.repositories;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import unlp.info.bd2.model.Supplier;
import java.util.List;

@Repository
public class SupplierRepository {

    @Autowired
    private SessionFactory sessionFactory;

    public void save(Supplier supplier) {
        sessionFactory.getCurrentSession().persist(supplier);
    }

    public Supplier findById(Long id) {
        return sessionFactory.getCurrentSession().get(Supplier.class, id);
    }

    public List<Supplier> findAll() {
        return sessionFactory.getCurrentSession().createQuery("from Supplier", Supplier.class).getResultList();
    }

    public void delete(Supplier supplier) {
        sessionFactory.getCurrentSession().remove(supplier);
    }
}
