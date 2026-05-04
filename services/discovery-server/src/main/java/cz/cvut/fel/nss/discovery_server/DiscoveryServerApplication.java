package cz.cvut.fel.nss.discovery_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
//annotation for lb server, which will be used for service discovery and registration of microservices
@EnableEurekaServer
/**
 * @author Matěj Kovařík
 */
public class DiscoveryServerApplication {
	public static void main(String[] args) {
		SpringApplication.run(DiscoveryServerApplication.class, args);
	}
}
