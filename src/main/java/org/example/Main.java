package org.example;

import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.example.components.PooledObject;
import org.example.implementations.ObjectPoolImpl;

@Slf4j
public class Main {
    static void main() {
        val capacity = 10;
        val m = new PoolExecutor(capacity);
        val pool = new ObjectPoolImpl<>(capacity, PooledObject::new);

        log.info("Running first time (pool objects will be created)");
        m.execute(pool);
        log.info("Running second time (pool objects released and present in pool)");
        m.execute(pool);

        log.info("Completed");
    }
}
