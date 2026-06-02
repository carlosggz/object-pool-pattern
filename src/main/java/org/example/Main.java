package org.example;

import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.example.components.PooledObject;
import org.example.contracts.ObjectPool;
import org.example.implementations.ObjectPoolImpl;


import java.util.concurrent.ThreadFactory;
import java.util.stream.IntStream;

@Slf4j
public class Main {
    static void main() {
        val m = new Main(10);

        log.info("Running first time (pool objects will be created)");
        m.executeOnPool();
        log.info("Running second time (pool objects released and present in pool)");
        m.executeOnPool();

        log.info("Completed");
    }

    private final ObjectPool<PooledObject> pool;
    private final ThreadFactory factory;
    private final int capacity;

    public Main(int capacity) {
        this.capacity = capacity;
        this.pool = new ObjectPoolImpl<>(capacity, PooledObject::new);
        this.factory = Thread.ofVirtual().factory();
    }

    public void executeOnPool() {
        val threads = IntStream
                .range(0, capacity)
                .mapToObj(i -> getThread())
                .toList();

        threads.forEach(Thread::start);

        threads.forEach(t -> {
            try {
                t.join();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
    }

    private Thread getThread() {
        return factory.newThread(() -> {
            try {
                val obj = pool.acquire();
                obj.doSomething();
                pool.release(obj);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
