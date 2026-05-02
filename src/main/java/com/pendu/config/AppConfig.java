package com.pendu.config;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.context.annotation.*;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.*;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;

/**
 * Configuration racine : base de données, JPA, Hibernate, transactions.
 */
@Configuration
@ComponentScan(basePackages = {"com.pendu.service", "com.pendu.repository"})
@EnableJpaRepositories(basePackages = "com.pendu.repository")
@EnableTransactionManagement
public class AppConfig {

    //  DataSource MySQL (HikariCP)
    @Bean
    public DataSource dataSource() {
        HikariDataSource ds = new HikariDataSource();
        ds.setDriverClassName("com.mysql.cj.jdbc.Driver");
        ds.setJdbcUrl("jdbc:mysql://localhost:3306/pendu_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC");
        ds.setUsername("root");
        ds.setPassword("root123");
        ds.setMaximumPoolSize(10);
        return ds;
    }

    // EntityManagerFactory (JPA/Hibernate)
    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory() {
        LocalContainerEntityManagerFactoryBean em =
                new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource());
        em.setPackagesToScan("com.pendu.model");

        HibernateJpaVendorAdapter vendor = new HibernateJpaVendorAdapter();
        em.setJpaVendorAdapter(vendor);

        Properties props = new Properties();
        props.setProperty("hibernate.hbm2ddl.auto", "update");
        props.setProperty("hibernate.show_sql", "false");
        props.setProperty("hibernate.format_sql", "false");
        em.setJpaProperties(props);

        return em;
    }

    //  Gestionnaire de transactions
    @Bean
    public PlatformTransactionManager transactionManager(
            EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
