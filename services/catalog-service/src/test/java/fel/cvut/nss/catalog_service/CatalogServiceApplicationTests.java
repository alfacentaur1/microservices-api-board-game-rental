package fel.cvut.nss.catalog_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import fel.cvut.nss.catalog_service.search.BoardGameSearchRepository;

@SpringBootTest(properties = {
		"eureka.client.enabled=false",
		"spring.cloud.discovery.enabled=false"
})
class CatalogServiceApplicationTests {

	@MockitoBean
	private BoardGameSearchRepository boardGameSearchRepository;

	@Test
	void contextLoads() {
	}

}
