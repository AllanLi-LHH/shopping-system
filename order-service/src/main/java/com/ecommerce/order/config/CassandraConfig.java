package com.ecommerce.order.config;

import com.datastax.oss.driver.api.core.CqlSession;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.net.InetSocketAddress;

@Slf4j
@Configuration
public class CassandraConfig {

    @Value("${spring.cassandra.contact-points}")
    private String contactPoints;

    @Value("${spring.cassandra.port}")
    private int port;

    @Value("${spring.cassandra.keyspace-name}")
    private String keyspaceName;

    @Value("${spring.cassandra.local-datacenter}")
    private String localDatacenter;

    @Value("${spring.cassandra.username}")
    private String username;

    @Value("${spring.cassandra.password}")
    private String password;

    /**
     * Initialize keyspace and UDT before application starts
     * This runs before Spring Data Cassandra tries to connect
     */
    @PostConstruct
    public void initializeKeyspace() {
        log.info("Initializing Cassandra keyspace: {}", keyspaceName);
        
        try (CqlSession session = CqlSession.builder()
                .addContactPoint(new InetSocketAddress(contactPoints, port))
                .withLocalDatacenter(localDatacenter)
                .withAuthCredentials(username, password)
                .build()) {
            
            // Create keyspace
            log.info("Creating keyspace if not exists: {}", keyspaceName);
            session.execute(
                "CREATE KEYSPACE IF NOT EXISTS " + keyspaceName + 
                " WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1}"
            );
            
            // Use the keyspace
            session.execute("USE " + keyspaceName);
            
            // Create UDT for order items
            log.info("Creating order_item UDT if not exists");
            session.execute(
                "CREATE TYPE IF NOT EXISTS order_item (" +
                "    item_id bigint," +
                "    item_name text," +
                "    quantity int," +
                "    price decimal," +
                "    subtotal decimal" +
                ")"
            );
            
            log.info("Cassandra keyspace and UDT initialized successfully");
            
        } catch (Exception e) {
            log.error("Failed to initialize Cassandra keyspace. Make sure Cassandra is running at {}:{}", 
                     contactPoints, port, e);
            throw new RuntimeException("Failed to initialize Cassandra keyspace", e);
        }
    }
}
