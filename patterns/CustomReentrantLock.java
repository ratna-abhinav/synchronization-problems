package patterns;


import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.LockSupport;

class ReentrantLock1 {
    private Thread owner;
    private int holdCount;

    public ReentrantLock1() {
        owner = null;
        holdCount = 0;
    }

    public synchronized void lock() throws InterruptedException {
        Thread currentThread = Thread.currentThread();
        if (owner == currentThread) {
            holdCount++;
            return;
        }
        while (owner != null) {
            wait();
        }
        owner = currentThread;
        holdCount++;
    }

    public synchronized void unlock() {
        if (owner != Thread.currentThread()) {
            throw new IllegalMonitorStateException("Calling thread doesn't hold the lock");
        }
        holdCount--;
        if (holdCount == 0) {
            owner = null;
            notifyAll();
        }
    }
}

class FIFOReentrantLock {
    private final AtomicBoolean locked;
    private final Queue<Thread> waitingThreads;
    private volatile Thread owner;
    private int holdCount;

    public FIFOReentrantLock() {
        locked = new AtomicBoolean(false);
        waitingThreads = new ConcurrentLinkedQueue<>();
        owner = null;
        holdCount = 0;
    }

    private void acquire(boolean interruptible) throws InterruptedException {
        Thread currentThread = Thread.currentThread();
        if (owner == currentThread) {
            holdCount++;
            return;
        }
        boolean wasInterrupted = false;
        waitingThreads.offer(currentThread);
        while (waitingThreads.peek() != currentThread || !locked.compareAndSet(false, true)) {
            LockSupport.park(this);
            if (Thread.interrupted()) {
                if (interruptible) {
                    waitingThreads.remove(currentThread);
                    LockSupport.unpark(waitingThreads.peek());
                    throw new InterruptedException();
                }
                wasInterrupted = true;
            }
        }
        waitingThreads.remove(currentThread);
        owner = currentThread;
        holdCount++;
        if (wasInterrupted) {
            Thread.currentThread().interrupt();
        }
    }

    public void lock() {
        try {
            acquire(false);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void lockInterruptibly() throws InterruptedException {
        if (Thread.interrupted()) {
            throw new InterruptedException();
        }
        acquire(true);
    }

    public void unlock() {
        if (owner != Thread.currentThread()) {
            throw new IllegalMonitorStateException("Calling thread doesn't hold the lock");
        }
        holdCount--;
        if (holdCount == 0) {
            owner = null;
            locked.getAndSet(false);
            LockSupport.unpark(waitingThreads.peek());
        }
    }
}

public class CustomReentrantLock {
    public static void main(String[] args) {

    }
}
