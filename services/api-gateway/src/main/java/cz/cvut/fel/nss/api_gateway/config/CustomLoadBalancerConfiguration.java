package cz.cvut.fel.nss.api_gateway.config;

import org.springframework.cloud.loadbalancer.core.RandomLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ReactorServiceInstanceLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

/**
 * @author Matěj Kovařík
 */
public class CustomLoadBalancerConfiguration {

    /**
     * Creates a random load balancer for the current service.
     *
     * @param environment Spring environment used to resolve the service name
     * @param loadBalancerClientFactory factory providing service instance suppliers
     * @return random load balancer for the current service
     */
    @Bean
    public ReactorServiceInstanceLoadBalancer randomLoadBalancer(Environment environment,
                                                                 LoadBalancerClientFactory loadBalancerClientFactory) {
        String name = environment.getProperty(LoadBalancerClientFactory.PROPERTY_NAME);
        return new RandomLoadBalancer(loadBalancerClientFactory
                .getLazyProvider(name, ServiceInstanceListSupplier.class),
                name);
    }
}