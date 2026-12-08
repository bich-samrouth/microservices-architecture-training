package co.khmer.samrouth.ecommerce.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@EnableJpaRepositories(basePackages = { "co.khmer.samrouth.ecommerce.payment.persistence"})
@EntityScan(basePackages = { "co.khmer.samrouth.ecommerce.payment.persistence" })
@SpringBootApplication
@EnableDiscoveryClient
public class PaymentServiceApplication {
     static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
