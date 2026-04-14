package unlp.info.bd2.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tour_guide_user")   // tabla propia con TODAS las columnas del padre + education
// Sin @PrimaryKeyJoinColumn — no hay FK al padre en TABLE_PER_CLASS
// Sin @DiscriminatorValue — no aplica
public class TourGuideUser extends User {

    @Column
    private String education;

    @ManyToMany(mappedBy = "tourGuideList")
    private List<Route> routes = new ArrayList<>();

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public List<Route> getRoutes() {
        return routes;
    }

    public void setRoutes(List<Route> routes) {
        this.routes = routes;
    }
}
