package problems3;


import patterns.common.LightSwitch;

import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

class SinglyLinkedList<T> {
    volatile Node<T> head;

    static class Node<T> {
        final T data;
        volatile Node<T> next;

        Node(T data) {
            this.data = data;
            this.next = null;
        }
    }

    public void add(T data) {
        Node<T> newNode = new Node<>(data);
        if (head == null) {
            head = newNode;
            return;
        }
        Node<T> current = head;
        while (current.next != null) {
            current = current.next;
        }
        current.next = newNode;
    }

    public boolean search(T data) {
        Node<T> current = head;
        while (current != null) {
            if (Objects.equals(current.data, data)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    public boolean delete(T data) {
        if (head == null) {
            return false;
        }
        if (Objects.equals(head.data, data)) {
            head = head.next;
            return true;
        }

        Node<T> current = head;
        while (current.next != null) {
            if (Objects.equals(current.next.data, data)) {
                current.next = current.next.next;
                return true;
            }
            current = current.next;
        }
        return false;
    }
}

class SID {
    public final Semaphore insertMutex;
    public final Semaphore searchersInside;
    public final LightSwitch searchSwitch;
    public final Semaphore turnstile;
    private final SinglyLinkedList<Integer> list;
    public final Queue<String> logs;

    public SID() {
        insertMutex = new Semaphore(1, true);
        searchersInside = new Semaphore(1, true);
        turnstile = new Semaphore(1, true);
        searchSwitch = new LightSwitch();
        list = new SinglyLinkedList<Integer>();
        logs = new ConcurrentLinkedQueue<>();
    }

    public void searcher(int x) throws InterruptedException {
        turnstile.acquire();
        turnstile.release();

        searchSwitch.lock(searchersInside);
        try {
            logs.add(x + " is present = " + list.search(x));
        } finally {
            searchSwitch.unlock(searchersInside);
        }
    }

    public void inserter(int x) throws InterruptedException {
        turnstile.acquire();
        turnstile.release();

        insertMutex.acquire();
        try {
            list.add(x);
            logs.add(x + " is added to the list");
        } finally {
            insertMutex.release();
        }
    }

    public void deleter(int x) throws InterruptedException {
        turnstile.acquire();
        try {
            searchersInside.acquire();
            try {
                insertMutex.acquire();
                try {
                    logs.add(x + " is deleted = " + list.delete(x));
                } finally {
                    insertMutex.release();
                }
            } finally {
                searchersInside.release();
            }
        } finally {
            turnstile.release();
        }
    }
}

class SIDUsingLock {

    private final ReentrantReadWriteLock rwl;
    private final ReentrantReadWriteLock.ReadLock readLock;
    private final ReentrantReadWriteLock.WriteLock writeLock;
    private final ReentrantLock lock;
    private final SinglyLinkedList<Integer> list;
    public final Queue<String> logs;

    public SIDUsingLock() {
        rwl = new ReentrantReadWriteLock(true);
        readLock = rwl.readLock();
        writeLock = rwl.writeLock();
        list = new SinglyLinkedList<>();
        logs = new ConcurrentLinkedQueue<>();
        lock = new ReentrantLock(true);
    }

    public void searcher(int x) throws InterruptedException {
        readLock.lock();
        try {
            boolean found = list.search(x);
            logs.add(x + " is present = " + found);
        } finally {
            readLock.unlock();
        }
    }

    public void inserter(int x) throws InterruptedException {
        lock.lock();
        try {
            readLock.lock();
            try {
                list.add(x);
                logs.add(x + " is added to the list");
            } finally {
                readLock.unlock();
            }
        } finally {
            lock.unlock();
        }
    }

    public void deleter(int x) throws InterruptedException {
        writeLock.lock();
        try {
            boolean deleted = list.delete(x);
            logs.add(x + " is deleted = " + deleted);
        } finally {
            writeLock.unlock();
        }
    }
}

public class SearchInsertDeleteProblem {
    public static void main(String[] args) throws InterruptedException {
        SID sid = new SID();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 1; i <= 5; i++) {
                int val = i;
                executor.submit(() -> {
                    try {
                        sid.inserter(val);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }

            for (int i = 1; i <= 10; i++) {
                int val = (i % 5) + 1;
                executor.submit(() -> {
                    try {
                        sid.searcher(val);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }

            for (int i = 1; i <= 3; i++) {
                int val = i;
                executor.submit(() -> {
                    try {
                        sid.deleter(val);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }
        }
        sid.logs.forEach(System.out::println);
    }
}
