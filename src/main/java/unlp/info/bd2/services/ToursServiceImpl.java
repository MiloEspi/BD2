package unlp.info.bd2.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import unlp.info.bd2.model.*;
import unlp.info.bd2.repositories.*;
import unlp.info.bd2.utils.ToursException;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service // ¡Acá está la anotación! Spring registrará esta clase como el Coordinador
@Transactional // Garantiza que todos los métodos se ejecuten dentro de una transacción atómica
public class ToursServiceImpl implements ToursService {

    // "Contratamos" a los empleados (los Repositorios que armamos antes)
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private PurchaseRepository purchaseRepository;

    @Autowired
    private RouteRepository routeRepository;

    
    // =========================================================================
    // a. Creación de entidades persistentes (Ejemplo con User)
    // =========================================================================
    @Override
    public User createUser(String username, String password, String fullName, String email, Date birthdate, String phoneNumber) throws ToursException {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setName(fullName);
        user.setEmail(email);
        user.setBirthdate(birthdate);
        user.setPhoneNumber(phoneNumber);
        
        userRepository.save(user); // Llamamos al DAO/Repositorio
        return user;
    }

    // =========================================================================
    // b. Actualización del precio de un servicio existente
    // =========================================================================
    @Override
    public Service updateServicePriceById(Long id, float newPrice) throws ToursException {
        Service service = serviceRepository.findById(id);
        if (service == null) {
            throw new ToursException("El servicio no existe");
        }
        
        service.setPrice(newPrice);
        // NOTA: Como estamos dentro de un @Transactional y cargamos el objeto con el Repositorio,
        // este ya está en un estado persistente ("Managed"). Al finalizar el método, 
        // Hibernate autodetecta que el precio cambió y hace el UPDATE en la BD automáticamente.
        // Opcionalmente podrías llamar a serviceRepository.update(service);
        
        return service;
    }

    // =========================================================================
    // c. Agregar un nuevo ítem a una compra existente
    // =========================================================================
    @Override
    public ItemService addItemToPurchase(Service service, int quantity, Purchase purchase) throws ToursException {
        // Enlazar los objetos de negocio
        ItemService newItem = new ItemService();
        newItem.setService(service);
        newItem.setQuantity(quantity);
        
        // Agregar usando el comportamiento de negocio ya definido en Purchase (model)
        purchase.addItem(newItem, service.getPrice() * quantity);
        
        // Se lo pasamos al repositorio de compras
        // Nota: Por tener CascadeType.ALL marcado en la lista de items adentro de Purchase.java 
        // hacerle save a Purchase guardará automáticamente el nuevo ItemService asociado.
        purchaseRepository.save(purchase);
        
        return newItem;
    }

    // =========================================================================
    // d. Eliminar una ruta existente siempre y cuando no tenga compras
    // =========================================================================
    @Override
    public void deleteRoute(Route route) throws ToursException {
        // 1. Validamos la regla de negocio
        if (purchaseRepository.hasPurchases(route)) {
            // Lanzamos la excepción para cancelar la transacción (El Matafuego!)
            throw new ToursException("No se puede eliminar porque esta ruta ya tiene pasajes vendidos");
        }
        
        // 2. Si no tiene compras asociadas, llamamos por fin al delete
        routeRepository.delete(route);
    }
    
    // (Omitiendo la implementación del resto de la interfaz para que quede como ejemplo base)
    
    // [...]
    
    @Override
    public DriverUser createDriverUser(String username, String password, String fullName, String email, Date birthdate, String phoneNumber, String expedient) throws ToursException {
        DriverUser driver = new DriverUser();
        // Variables heredadas de User
        driver.setUsername(username);
        driver.setPassword(password);
        driver.setName(fullName);
        driver.setEmail(email);
        driver.setBirthdate(birthdate);
        driver.setPhoneNumber(phoneNumber);
        
        // Variable propia de DriverUser
        driver.setExpedient(expedient);
        
        // Guardamos todo junto usando el Repositorio del padre (Mágico!)
        userRepository.save(driver);
        
        return driver;
    }
    
    @Override
    public TourGuideUser createTourGuideUser(String username, String password, String fullName, String email, Date birthdate, String phoneNumber, String education) throws ToursException { 
        TourGuideUser tourGuide = new TourGuideUser();
        // Variables heredadas de User
        tourGuide.setUsername(username);
        tourGuide.setPassword(password);
        tourGuide.setName(fullName);
        tourGuide.setEmail(email);
        tourGuide.setBirthdate(birthdate);
        tourGuide.setPhoneNumber(phoneNumber);
        // Variable propia de TourGuideUser
        tourGuide.setEducation(education);
        // Guardamos todo junto usando el Repositorio del padre (Mágico!)
        userRepository.save(tourGuide);
        return tourGuide;

     }
    @Override
    public Optional<User> getUserById(Long id) throws ToursException { 
        User user = userRepository.findById(id);
        return Optional.ofNullable(user); // Lo mete en la "caja" de Optional
    }
    @Override
    public Optional<User> getUserByUsername(String username) throws ToursException { return Optional.empty(); }
    @Override
    public User updateUser(User user) throws ToursException { return null; }
    @Override
    public void deleteUser(User user) throws ToursException { }
    @Override
    public Stop createStop(String name, String description) throws ToursException { return null; }
    @Override
    public List<Stop> getStopByNameStart(String name) { return null; }
    @Override
    public Route createRoute(String name, float price, float totalKm, int maxNumberOfUsers, List<Stop> stops) throws ToursException { return null; }
    @Override
    public Optional<Route> getRouteById(Long id) { return Optional.empty(); }
    @Override
    public List<Route> getRoutesBelowPrice(float price) { return null; }
    @Override
    public void assignDriverByUsername(String username, Long idRoute) throws ToursException { }
    @Override
    public void assignTourGuideByUsername(String username, Long idRoute) throws ToursException { }
    @Override
    public Supplier createSupplier(String businessName, String authorizationNumber) throws ToursException { return null; }
    @Override
    public Service addServiceToSupplier(String name, float price, String description, Supplier supplier) throws ToursException { return null; }
    @Override
    public Optional<Supplier> getSupplierById(Long id) { return Optional.empty(); }
    @Override
    public Optional<Supplier> getSupplierByAuthorizationNumber(String authorizationNumber) { return Optional.empty(); }
    @Override
    public Optional<Service> getServiceByNameAndSupplierId(String name, Long id) throws ToursException { return Optional.empty(); }
    @Override
    public Purchase createPurchase(String code, Route route, User user) throws ToursException {
        Purchase purchase = new Purchase();
        purchase.setCode(code);
        purchase.setDate(new Date());
        purchase.setRoute(route);
        purchase.setUser(user);
        purchaseRepository.save(purchase);
        return purchase;

     }
    @Override
    public Purchase createPurchase(String code, Date date, Route route, User user) throws ToursException { 
        Purchase purchase = new Purchase();
        purchase.setCode(code);
        purchase.setDate(date);
        purchase.setRoute(route);
        purchase.setUser(user);
        purchaseRepository.save(purchase);
        return purchase;
     }
    @Override
    public Optional<Purchase> getPurchaseByCode(String code) { return Optional.empty(); }
    @Override
    public void deletePurchase(Purchase purchase) throws ToursException { }
    @Override
    public Review addReviewToPurchase(int rating, String comment, Purchase purchase) throws ToursException { return null; }
    @Override
    public List<Purchase> getAllPurchasesOfUsername(String username) { return null; }
    @Override
    public List<User> getUserSpendingMoreThan(float mount) { return null; }
    @Override
    public List<Supplier> getTopNSuppliersInPurchases(int n) { return null; }
    @Override
    public long getCountOfPurchasesBetweenDates(Date start, Date end) { return 0; }
    @Override
    public List<Route> getRoutesWithStop(Stop stop) { return null; }
    @Override
    public Long getMaxStopOfRoutes() { return null; }
    @Override
    public List<Route> getRoutsNotSell() { return null; }
    @Override
    public List<Route> getTop3RoutesWithMaxRating() { return null; }
    @Override
    public Service getMostDemandedService() { return null; }
    @Override
    public List<TourGuideUser> getTourGuidesWithRating1() { return null; }
}
