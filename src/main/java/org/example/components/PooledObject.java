package org.example.components;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
public class PooledObject {
    @Getter
    private final String id =   UUID.randomUUID().toString();

    private final int timeout = new Random().nextInt(1, 10);

    public void doSomething() {
        log.info("[{}] Doing something...", id);

        try {
            log.info("[{}] Sleeping {} ...", id, timeout);
            TimeUnit.SECONDS.sleep(timeout);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        log.info("[{}] Done", id);
    }
}
