package school.sptech.projeto_extensao.Config;

import org.springframework.cache.Cache;
import org.springframework.cache.concurrent.ConcurrentMapCache;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TtlCacheManager extends ConcurrentMapCacheManager {

    private final Duration ttl;

    public TtlCacheManager(Duration ttl) {
        this.ttl = ttl;
    }

    @Override
    protected Cache createConcurrentMapCache(String name) {
        return new ConcurrentMapCache(name) {
            private final Map<Object, Instant> expiracoes = new ConcurrentHashMap<>();

            @Override
            public ValueWrapper get(Object key) {
                removerSeExpirado(key);
                return super.get(key);
            }

            @Override
            public <T> T get(Object key, Class<T> type) {
                removerSeExpirado(key);
                return super.get(key, type);
            }

            @Override
            public void put(Object key, Object value) {
                expiracoes.put(key, Instant.now().plus(ttl));
                super.put(key, value);
            }

            @Override
            public ValueWrapper putIfAbsent(Object key, Object value) {
                removerSeExpirado(key);
                ValueWrapper existente = super.get(key);
                if (existente != null) {
                    return existente;
                }
                expiracoes.put(key, Instant.now().plus(ttl));
                super.put(key, value);
                return super.get(key);
            }

            @Override
            public void evict(Object key) {
                expiracoes.remove(key);
                super.evict(key);
            }

            @Override
            public void clear() {
                expiracoes.clear();
                super.clear();
            }

            private void removerSeExpirado(Object key) {
                Instant expiracao = expiracoes.get(key);
                if (expiracao != null && !Instant.now().isBefore(expiracao)) {
                    super.evict(key);
                    expiracoes.remove(key, expiracao);
                }
            }
        };
    }
}
