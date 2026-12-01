package school.sptech.projeto_extensao.Config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;

import java.time.Duration;

@TestConfiguration(proxyBeanMethods = false)
@EnableCaching
public class CacheTestConfig {

    @Bean
    CacheManager cacheManager() {
        return new TtlCacheManager(Duration.ofSeconds(1));
    }
}
