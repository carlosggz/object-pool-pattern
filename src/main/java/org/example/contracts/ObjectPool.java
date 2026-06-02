package org.example.contracts;

import org.example.exceptions.InvalidPoolObject;
import org.example.exceptions.PoolExhaustedException;

public interface ObjectPool<T> {
    T acquire() throws PoolExhaustedException;
    void release(T object) throws InvalidPoolObject;
}
