package unlp.info.bd2.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = "unlp.info.bd2.repositories")
public class SpringDataConfiguration {
    // Spring Boot auto-configura DataSource, EntityManagerFactory y TransactionManager
    // a partir de application.properties. No necesita código adicional aquí.
}
