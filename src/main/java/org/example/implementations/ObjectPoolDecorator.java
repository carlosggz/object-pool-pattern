package org.example.implementations;

import io.github.resilience4j.core.functions.CheckedSupplier;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.example.contracts.ObjectPool;
import org.example.exceptions.InvalidPoolObject;
import org.example.exceptions.PoolExhaustedException;

import java.time.Duration;

@Slf4j
public class ObjectPoolDecorator<T> implements ObjectPool<T> {

    private final ObjectPool<T> objectPool;
    private final CheckedSupplier<T> acquireSupplier;

    public ObjectPoolDecorator(ObjectPool<T> objectPool) {
        this.objectPool = objectPool;

        var config = RetryConfig.custom()
                .maxAttempts(2)
                .waitDuration(Duration.ofMillis(500))
                .retryOnException(e -> e instanceof PoolExhaustedException)
                .failAfterMaxAttempts(true)
                .build();

        var registry = RetryRegistry.of(config);

        var retry = registry.retry("ObjectPoolDecorator");

        this.acquireSupplier = retry.decorateCheckedSupplier(() -> {
            log.info("Trying to acquire object on supplier...");
            val result = objectPool.acquire();
            log.info("Acquired object on supplier...");
            return result;
        });
    }

    @Override
    public T acquire() throws PoolExhaustedException {
        try {
            return acquireSupplier.get();
        } catch (Throwable e) {
            log.error("Error acquiring object on supplier...");
            if (e.getCause() instanceof PoolExhaustedException poolExhaustedException) {
                throw poolExhaustedException;
            }
            throw new RuntimeException(e);
        }
    }

    @Override
    public void release(T object) throws InvalidPoolObject {
        log.info("Releasing object on supplier...");
        objectPool.release(object);
        log.info("Released object on supplier...");
    }
}
