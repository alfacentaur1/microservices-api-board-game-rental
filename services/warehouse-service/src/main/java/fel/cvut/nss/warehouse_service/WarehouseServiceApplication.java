package fel.cvut.nss.warehouse_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

/**
 * Spring Boot entry point for the warehouse service.
 *
 * @author Matěj Kovařík
 */
@SpringBootApplication
@EnableCaching
public class WarehouseServiceApplication {
	/**
	 * Starts the warehouse service application.
	 *
	 * @param args command-line arguments
	 */
	public static void main(String[] args) {
		SpringApplication.run(WarehouseServiceApplication.class, args);
	}

	/**
	 * Provides an HTTP client bean for service-to-service communication.
	 *
	 * @return RestTemplate instance
	 */
	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}
}
