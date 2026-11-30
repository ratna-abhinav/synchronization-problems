package problems2;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

class DS {

    private final Semaphore potFull;
    private final Semaphore potEmpty;
    private final Semaphore mutex;
    private int servings;
    private int totalServings;

    public DS(int n) {
        potFull = new Semaphore(0);
        potEmpty = new Semaphore(0);
        mutex = new Semaphore(1);
        servings = 0;
        totalServings = n;
    }

    public void cook() throws InterruptedException {
        while (!Thread.currentThread().isInterrupted()) {
            potEmpty.acquire();
            try {
                putServingsInPot();
            } finally {
                potFull.release();
            }
        }
    }

    private void putServingsInPot() throws InterruptedException {
        System.out.println("Cook is filling the pot :>");
        Thread.sleep(3000);
    }

    public void savage() throws InterruptedException {
        while (!Thread.currentThread().isInterrupted()) {
            mutex.acquire();
            try {
                if (servings == 0) {
                    potEmpty.release();
                    potFull.acquireUninterruptibly();  // if this is interrupted, even then we'll update servings because cook() has already cooked
                    servings = totalServings;
                }
                servings--;
                System.out.println(Thread.currentThread().getName() + " is eating from the pot :>");
            } finally {
                mutex.release();
            }
            takeServingsFromPot();
        }
    }

    private void takeServingsFromPot() throws InterruptedException {
        Thread.sleep(2000);
    }
}

public class DiningSavage {
    public static void main(String[] args) throws InterruptedException {
        DS ds = new DS(3);
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            executor.submit(() -> {
                Thread.currentThread().setName("Cook");
                try {
                    ds.cook();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });

            for (int i = 1; i <= 5; i++) {
                final int savageId = i;
                executor.submit(() -> {
                    Thread.currentThread().setName("Savage-" + savageId);
                    try {
                        ds.savage();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }

            Thread.sleep(10000);
            executor.shutdownNow();
        }
    }
}
