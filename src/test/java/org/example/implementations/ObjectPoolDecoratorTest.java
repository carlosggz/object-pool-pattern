package org.example.implementations;

import lombok.SneakyThrows;
import lombok.val;
import org.example.components.PooledObject;
import org.example.exceptions.InvalidPoolObject;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

class ObjectPoolDecoratorTest {

    @Test
    @SneakyThrows
    void acquireCallsPoolMethod() {
        //given
        val pool = Mockito.spy(new ObjectPoolImpl<>(2, PooledObject::new));
        val decorator = new ObjectPoolDecorator<>(pool);

        //when
        val obj = decorator.acquire();

        //then
        assertNotNull(obj);
        verify(pool).acquire();
    }

    @Test
    @SneakyThrows
    void releaseCallsPoolMethod() {
        //given
        val pool = Mockito.spy(new ObjectPoolImpl<>(2, PooledObject::new));
        val decorator = new ObjectPoolDecorator<>(pool);
        val obj = decorator.acquire();

        //when
        decorator.release(obj);

        //then
        assertNotNull(obj);
        verify(pool).release(obj);
    }

    @Test
    @SneakyThrows
    void whenNoObjectIsNotAvailableThenItRetries() {
        //given
        val pool = new ObjectPoolImpl<>(1, PooledObject::new);
        val decorator = new ObjectPoolDecorator<>(pool);
        val obj1 = decorator.acquire();

        Thread.ofVirtual().start(() -> {
            try {
                Thread.sleep(200);
                decorator.release(obj1);
            } catch (InterruptedException | InvalidPoolObject e) {
                throw new RuntimeException(e);
            }
        });

        //when
        val obj2 = decorator.acquire();

        //then
        assertNotNull(obj2);
    }
}