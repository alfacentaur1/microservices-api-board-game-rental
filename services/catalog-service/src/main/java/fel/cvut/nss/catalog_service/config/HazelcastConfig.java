package fel.cvut.nss.catalog_service.config;

import com.hazelcast.config.Config;
import com.hazelcast.config.MapConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
/**
 * @author Matěj Kovařík
 */
public class HazelcastConfig {
    /**
     * Configures Hazelcast caches used by the catalog service.
     *
     * @return Hazelcast configuration with TTL for board game and review maps
     */
    @Bean
    public Config customDazelcastConfig() {
        Config config = new Config();
        //saves as map into hazelcast with name "boardGames" and "reviews" and sets time to live to 60 seconds
        config.addMapConfig(new MapConfig("boardGames").setTimeToLiveSeconds(60));
        config.addMapConfig(new MapConfig("reviews").setTimeToLiveSeconds(60));
        return config;
    }
}
