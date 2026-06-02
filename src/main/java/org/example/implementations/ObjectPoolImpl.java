package org.example.implementations;

import lombok.NonNull;
import lombok.val;
import org.example.contracts.ObjectPool;
import org.example.exceptions.InvalidPoolObject;
import org.example.exceptions.PoolExhaustedException;

import java.util.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

public class ObjectPoolImpl<T> implements ObjectPool<T> {
    private final List<T> available = new LinkedList<>();
    private final Set<T> created = new HashSet<>();
    private final Lock lock = new ReentrantLock();
    private final int capacity;
    private final Supplier<T> factory;

    public ObjectPoolImpl(int capacity, Supplier<T> factory) {
        assert capacity > 0 : "capacity must be greater than zero";
        assert !Objects.isNull(factory) : "factory must not be null";

        this.capacity = capacity;
        this.factory = factory;
    }

    @Override
    public T acquire() throws PoolExhaustedException {
        lock.lock();

        try {
            if (!available.isEmpty()) {
                return available.removeFirst();
            }

            if (created.size() == capacity) {
                throw new PoolExhaustedException("Pool is exhausted");
            }

            val toReturn = factory.get();
            created.add(toReturn);
            return toReturn;

        } finally {
            lock.unlock();
        }
    }

    @Override
    public void release(@NonNull T object) throws InvalidPoolObject {

        lock.lock();

        try {
            if (!created.contains(object)) {
                throw new InvalidPoolObject("Object does not belong to this pool");
            }
            available.add(object);
        } finally {
            lock.unlock();
        }
    }
}
