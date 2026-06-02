package org.example.implementations;

import lombok.SneakyThrows;
import lombok.val;
import org.example.components.PooledObject;
import org.example.exceptions.InvalidPoolObject;
import org.example.exceptions.PoolExhaustedException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ObjectPoolImplTest {

    @Test
    @SneakyThrows
    void acquireReturnObjectWhenCapacityIsNotExceeded() {
        //given
        val pool = new ObjectPoolImpl<>(2, PooledObject::new);

        //when
        val obj1 = pool.acquire();
        val obj2 = pool.acquire();

        //then
        assertNotNull(obj1);
        assertNotNull(obj2);
    }

    @Test
    @SneakyThrows
    void acquireThrowsExceptionWhenCapacityIsExceeded() {
        //given
        val pool = new ObjectPoolImpl<>(1, PooledObject::new);
        pool.acquire();

        //when/then
        assertThrows(PoolExhaustedException.class, pool::acquire);
    }

    @Test
    void releaseWithNullObjectThrowsException() {
        //given
        val pool = new ObjectPoolImpl<>(1, PooledObject::new);

        //when/then
        assertThrows(NullPointerException.class, () -> pool.release(null));
    }

    @Test
    @SneakyThrows
    void releaseWithValidObjectRestoreObject() {
        //given
        val pool = new ObjectPoolImpl<>(1, PooledObject::new);
        val obj1 = pool.acquire();

        //when
        pool.release(obj1);

        //then
        val obj2 = pool.acquire();
        assertEquals(obj1, obj2);
    }

    @Test
    void releaseWithInvalidObjectThrowsException() {
        //given
        val pool = new ObjectPoolImpl<>(1, PooledObject::new);

        //when/then
        assertThrows(InvalidPoolObject.class, () -> pool.release(new PooledObject()));
    }
}