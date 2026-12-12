package com.cinepulse.collection;

import java.util.Collection;
import java.util.LinkedList;

public class BoundedWatchHistory<T> extends LinkedList<T> {
    private static final long serialVersionUID = 1L;
    private final int maxCapacity;

    public BoundedWatchHistory(int maxCapacity) {
        if (maxCapacity <= 0) {
            throw new IllegalArgumentException("Max capacity must be positive");
        }
        this.maxCapacity = maxCapacity;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    @Override
    public boolean add(T element) {
        addFirst(element);
        return true;
    }

    @Override
    public void addFirst(T element) {
        super.addFirst(element);
        enforceCapacity();
    }

    @Override
    public void addLast(T element) {
        super.addLast(element);
        while (size() > maxCapacity) {
            super.removeFirst();
        }
    }

    @Override
    public boolean addAll(Collection<? extends T> c) {
        boolean modified = false;
        for (T item : c) {
            add(item);
            modified = true;
        }
        return modified;
    }

    private void enforceCapacity() {
        while (size() > maxCapacity) {
            super.removeLast();
        }
    }
}
