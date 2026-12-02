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
    private Thread owner;
    private int holdCount;

    public FIFOReentrantLock() {
        locked = new AtomicBoolean(false);
        waitingThreads = new ConcurrentLinkedQueue<>();
        owner = null;
        holdCount = 0;
    }

    public void lock() {
        Thread currentThread = Thread.currentThread();
        if (owner == currentThread) {
            holdCount++;
            return;
        }
        waitingThreads.add(currentThread);
        while (waitingThreads.peek() != currentThread || !locked.compareAndSet(false, true)) {
            LockSupport.park(this);
        }
        waitingThreads.remove();
        owner = currentThread;
        holdCount++;
    }

    public void unlock() {
        if (owner != Thread.currentThread()) {
            throw new IllegalMonitorStateException("Calling thread doesn't hold the lock");
        }
        holdCount--;
        if (holdCount == 0) {
            owner = null;
            locked.set(false);
            LockSupport.unpark(waitingThreads.peek());
        }
    }
}

public class CustomReentrantLock {
    public static void main(String[] args) {

    }
}
