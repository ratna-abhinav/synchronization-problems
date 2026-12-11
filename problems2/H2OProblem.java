package problems2;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Semaphore;

class H2O {

    private int oxygenCnt;
    private int hydrogenCnt;
    private final Semaphore mutex;
    private final CyclicBarrier barrier;
    private final Semaphore signalOxygen;
    private final Semaphore signalHydrogen;

    public H2O() {
        mutex = new Semaphore(1);
        barrier = new CyclicBarrier(3);
        signalOxygen = new Semaphore(0);
        signalHydrogen = new Semaphore(0);
    }

    public void oxygen() throws InterruptedException, BrokenBarrierException {
        mutex.acquire();
        oxygenCnt++;
        if (hydrogenCnt >= 2) {
            hydrogenCnt -= 2;
            oxygenCnt--;
            signalOxygen.release();
            signalHydrogen.release(2);
        } else {
            mutex.release();
        }
        signalOxygen.acquire();
        try {
            bond();
            barrier.await();
        } finally {
            mutex.release();
        }
    }

    public void hydrogen() throws InterruptedException, BrokenBarrierException {
        mutex.acquire();
        hydrogenCnt++;
        if (hydrogenCnt >= 2 && oxygenCnt >= 1) {
            hydrogenCnt -= 2;
            oxygenCnt--;
            signalHydrogen.release(2);
            signalOxygen.release();
        } else {
            mutex.release();
        }
        signalHydrogen.acquire();
        bond();
        barrier.await();
    }

    private void bond() {

    }
}


public class H2OProblem {
    public static void main(String[] args) {

    }
}
