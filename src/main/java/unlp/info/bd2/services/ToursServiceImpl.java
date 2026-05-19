package unlp.info.bd2.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import unlp.info.bd2.model.*;
import unlp.info.bd2.repositories.*;
import unlp.info.bd2.utils.ToursException;
import java.util.ArrayList;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ToursServiceImpl implements ToursService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private PurchaseRepository purchaseRepository;

    @Autowired
    private RouteRepository routeRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private StopRepository stopRepository;

    @Autowired
    private ItemServiceRepository itemServiceRepository;

    // =========================================================================
    // USUARIOS
    // =========================================================================

    @Override
    public User createUser(String username, String password, String fullName, String email, Date birthdate, String phoneNumber) throws ToursException {
        // TODO: implementar
        return null;
    }

    @Override
    public DriverUser createDriverUser(String username, String password, String fullName, String email, Date birthdate, String phoneNumber, String expedient) throws ToursException {
        // TODO: implementar
        return null;
    }

    @Override
    public TourGuideUser createTourGuideUser(String username, String password, String fullName, String email, Date birthdate, String phoneNumber, String education) throws ToursException {
        // TODO: implementar
        return null;
    }

    @Override
    public Optional<User> getUserById(Long id) throws ToursException {
        // TODO: implementar
        return Optional.empty();
    }

    @Override
    public Optional<User> getUserByUsername(String username) throws ToursException {
        // TODO: implementar
        return Optional.empty();
    }

    @Override
    public User updateUser(User user) throws ToursException {
        // TODO: implementar
        return null;
    }

    @Override
    public void deleteUser(User user) throws ToursException {
        // TODO: implementar
    }

    // =========================================================================
    // PARADAS
    // =========================================================================

    @Override
    public Stop createStop(String name, String description) throws ToursException {
        // TODO: implementar
        return null;
    }

    @Override
    public List<Stop> getStopByNameStart(String name) {
        // TODO: implementar
        return null;
    }

    // =========================================================================
    // RUTAS
    // =========================================================================

    @Override
    public Route createRoute(String name, float price, float totalKm, int maxNumberOfUsers, List<Stop> stops) throws ToursException {
        // TODO: implementar
        return null;
    }

    @Override
    public Optional<Route> getRouteById(Long id) {
        // TODO: implementar
        return Optional.empty();
    }

    @Override
    public List<Route> getRoutesBelowPrice(float price) {
        // TODO: implementar
        return null;
    }

    @Override
    public void assignDriverByUsername(String username, Long idRoute) throws ToursException {
        // TODO: implementar
    }

    @Override
    public void assignTourGuideByUsername(String username, Long idRoute) throws ToursException {
        // TODO: implementar
    }

    // =========================================================================
    // PROVEEDORES Y SERVICIOS
    // =========================================================================

    @Override
    public Supplier createSupplier(String businessName, String authorizationNumber) throws ToursException {
        // TODO: implementar
        return null;
    }

    @Override
    public Service addServiceToSupplier(String name, float price, String description, Supplier supplier) throws ToursException {
        // TODO: implementar
        return null;
    }

    @Override
    public Service updateServicePriceById(Long id, float newPrice) throws ToursException {
        // TODO: implementar
        return null;
    }

    @Override
    public Optional<Supplier> getSupplierById(Long id) {
        // TODO: implementar
        return Optional.empty();
    }

    @Override
    public Optional<Supplier> getSupplierByAuthorizationNumber(String authorizationNumber) {
        // TODO: implementar
        return Optional.empty();
    }

    @Override
    public Optional<Service> getServiceByNameAndSupplierId(String name, Long id) throws ToursException {
        // TODO: implementar
        return Optional.empty();
    }

    // =========================================================================
    // COMPRAS
    // =========================================================================

    @Override
    public Purchase createPurchase(String code, Route route, User user) throws ToursException {
        // TODO: implementar
        return null;
    }

    @Override
    public Purchase createPurchase(String code, Date date, Route route, User user) throws ToursException {
        // TODO: implementar
        return null;
    }

    @Override
    public ItemService addItemToPurchase(Service service, int quantity, Purchase purchase) throws ToursException {
        // TODO: implementar
        return null;
    }

    @Override
    public Optional<Purchase> getPurchaseByCode(String code) {
        // TODO: implementar
        return Optional.empty();
    }

    @Override
    public void deletePurchase(Purchase purchase) throws ToursException {
        // TODO: implementar
    }

    @Override
    public Review addReviewToPurchase(int rating, String comment, Purchase purchase) throws ToursException {
        // TODO: implementar
        return null;
    }

    // =========================================================================
    // CONSULTAS (Sección 2 del TP)
    // =========================================================================

    @Override
    public List<Purchase> getAllPurchasesOfUsername(String username) {
        return purchaseRepository.findByUserUsername(username);
    }

    @Override
    public List<User> getUserSpendingMoreThan(float mount) {
        return userRepository.findUsersSpendingMoreThan(mount);
    }

    @Override
    public List<Supplier> getTopNSuppliersInPurchases(int n) {
        Pageable pageable = org.springframework.data.domain.PageRequest.of(0, n);
        return supplierRepository.findTopNSuppliersInPurchases(pageable);
    }

    @Override
    public Long getCountOfPurchasesBetweenDates(Date start, Date end) {
        return purchaseRepository.countByDateBetween(start, end);
    }

    @Override
    public List<Route> getRoutesWithStop(Stop stop) {
        return routeRepository.findByStopsContaining(stop);
    }

    @Override
    public Long getMaxStopOfRoutes() {
        return routeRepository.findMaxStopOfRoutes();
    }

    @Override
    public List<Route> getRoutesNotSell() {
        return routeRepository.findRoutesNotSell();
    }

    @Override
    public List<Route> getTop3RoutesWithMaxRating() {
       Pageable pageable = org.springframework.data.domain.PageRequest.of(0, 3);
       return routeRepository.findRoutesWithBetterReview(pageable);
    }

    @Override
    public Service getMostDemandedService() {
        Pageable pageable = org.springframework.data.domain.PageRequest.of(0, 1);
        List<Service> services = serviceRepository.findMostDemandedService(pageable);
        return services.get(0);
    }

    @Override
    public List<TourGuideUser> getTourGuidesWithRating1() {
        return userRepository.getTourGuidesWithRating1();
    }
}
