package fel.cvut.nss.loan_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

/**
 * The main entry point for the Loan Service Spring Boot application.
 */
@SpringBootApplication
/**
 * @author Matěj Kovařík
 */
public class LoanServiceApplication {

	/**
	 * Starts the loan service application.
	 *
	 * @param args command-line arguments passed to the application
	 */
	public static void main(String[] args) {
		SpringApplication.run(LoanServiceApplication.class, args);
	}

	/**
	 * Creates a shared {@link RestTemplate} bean for outbound HTTP calls.
	 *
	 * @return configured {@link RestTemplate} instance
	 */
	@Bean
	@LoadBalanced
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}

}