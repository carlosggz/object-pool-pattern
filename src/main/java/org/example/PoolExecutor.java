package org.example;

import lombok.val;
import org.example.components.PooledObject;
import org.example.contracts.ObjectPool;

import java.util.concurrent.ThreadFactory;
import java.util.stream.IntStream;

public class PoolExecutor {
    private final ThreadFactory factory;
    private final int capacity;

    public PoolExecutor(int capacity) {
        this.capacity = capacity;
        this.factory = Thread.ofVirtual().factory();
    }

    public void execute(ObjectPool<PooledObject> pool) {
        val threads = IntStream
                .range(0, capacity)
                .mapToObj(i -> getThread(pool))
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

    private Thread getThread(ObjectPool<PooledObject> pool) {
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
