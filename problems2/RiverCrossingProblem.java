package problems2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

class RiverCross {
    private final Semaphore mutex;
    private int hackerCnt;
    private int serfCnt;
    private final CyclicBarrier barrier;
    private final Semaphore signalHackers;
    private final Semaphore signalSerfs;

    public RiverCross() {
        mutex = new Semaphore(1);
        barrier = new CyclicBarrier(4);
        signalHackers = new Semaphore(0);
        signalSerfs = new Semaphore(0);
    }

    public void executeHacker() throws InterruptedException, BrokenBarrierException {
        mutex.acquire();
        boolean isCaptain = false;
        hackerCnt++;
        if (hackerCnt == 4) {
            signalHackers.release(4);
            hackerCnt = 0;
            isCaptain = true;
        } else if (hackerCnt == 2 && serfCnt >= 2) {
            signalHackers.release(2);
            signalSerfs.release(2);
            serfCnt -= 2;
            hackerCnt = 0;
            isCaptain = true;
        } else {
            mutex.release();
        }
        signalHackers.acquire();
        board("Hacker");
        barrier.await();

        if (isCaptain) {
            rowBoat("Hacker");
            mutex.release();
        }
    }

    public void executeSerf() throws InterruptedException, BrokenBarrierException {
        mutex.acquire();
        boolean isCaptain = false;
        serfCnt++;
        if (serfCnt == 4) {
            signalSerfs.release(4);
            serfCnt = 0;
            isCaptain = true;
        } else if (serfCnt == 2 && hackerCnt >= 2) {
            signalHackers.release(2);
            signalSerfs.release(2);
            serfCnt = 0;
            hackerCnt -= 2;
            isCaptain = true;
        } else {
            mutex.release();
        }
        signalSerfs.acquire();
        board("Serf");
        barrier.await();

        if (isCaptain) {
            rowBoat("Serf");
            mutex.release();
        }
    }

    public void board(String role) throws InterruptedException {
        System.out.println(role + " boarded -> " + Thread.currentThread());
        Thread.sleep(50);
    }

    public void rowBoat(String captainRole) throws InterruptedException {
        System.out.println(">>> Captain (" + captainRole + ") is rowing the boat! <<<\n");
        Thread.sleep(100);
    }
}

public class RiverCrossingProblem {
    public static void main(String[] args) {
        RiverCross riverCross = new RiverCross();
        int totalHackers = 6;
        int totalSerfs = 6;

        List<Runnable> passengers = new ArrayList<>();
        for (int i = 0; i < totalHackers; i++) {
            passengers.add(() -> {
                try {
                    riverCross.executeHacker();
                } catch (InterruptedException | BrokenBarrierException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        for (int i = 0; i < totalSerfs; i++) {
            passengers.add(() -> {
                try {
                    riverCross.executeSerf();
                } catch (InterruptedException | BrokenBarrierException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        Collections.shuffle(passengers, ThreadLocalRandom.current());
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (Runnable passenger : passengers) {
                executor.submit(passenger);
            }
        }

        System.out.println("All boats crossed safely.");
    }
}
