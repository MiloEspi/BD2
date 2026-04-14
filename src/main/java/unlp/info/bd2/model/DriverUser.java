package unlp.info.bd2.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "driver_user")   // tabla propia con TODAS las columnas del padre + expedient
// Sin @PrimaryKeyJoinColumn — no hay FK al padre en TABLE_PER_CLASS
// Sin @DiscriminatorValue — no aplica
public class DriverUser extends User {

    @Column
    private String expedient;

    @ManyToMany(mappedBy = "driverList")
    private List<Route> routes = new ArrayList<>();

    public String getExpedient() {
        return expedient;
    }

    public void setExpedient(String expedient) {
        this.expedient = expedient;
    }

    public List<Route> getRoutes() {
        return routes;
    }

    public void setRoutes(List<Route> routes) {
        this.routes = routes;
    }
}
