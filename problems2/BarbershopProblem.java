package problems2;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

class BarberShop {

    private final Semaphore mutex;
    private final Semaphore customer;
    private final Semaphore barber;
    private final Semaphore customerDone;
    private final Semaphore barberDone;
    private int maxCapacity;
    private int curCustInShop;
    private AtomicInteger custId;

    public BarberShop(int n) {
        maxCapacity = n;
        mutex = new Semaphore(1);
        customer = new Semaphore(0);
        barber = new Semaphore(0);
        customerDone = new Semaphore(0);
        barberDone = new Semaphore(0);
        custId = new AtomicInteger(0);
    }

    public void barber() throws InterruptedException {
        customer.acquire();
        barber.release();

        try {
            cutHair();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            barberDone.release();
            customerDone.acquireUninterruptibly();
        }
    }

    private void cutHair() throws InterruptedException {
        System.out.println("Barber is cutting hair ...");
        Thread.sleep(1500);
    }

    public void customer() throws InterruptedException {
        int id = custId.getAndIncrement();
        mutex.acquire();
        if (curCustInShop == maxCapacity) {
            mutex.release();
            System.out.println("Customer " + id + " leaves as shop is Full :<");
            return;
        } else {
            curCustInShop++;
            mutex.release();
        }

        customer.release();
        try {
            barber.acquire();   // customers are waiting on the bench
        } catch (InterruptedException e) {
            if (customer.tryAcquire()) {
                // Successfully revoked our customer release permit before the barber took it
                mutex.acquireUninterruptibly();
                curCustInShop--;
                mutex.release();
                throw e;
            }
            // Barber already woke up for us; finish the handshake and preserve interrupt
            Thread.currentThread().interrupt();
            barber.acquireUninterruptibly();
        }

        try {
            getHairCut(id);
        } finally {
            barberDone.acquireUninterruptibly();
            customerDone.release();
            mutex.acquireUninterruptibly();
            curCustInShop--;
            mutex.release();
        }
    }

    private void getHairCut(int i) throws InterruptedException {
        System.out.println("Customer " + i + " is getting hair cut :>");
        Thread.sleep(1000);
    }
}

public class BarbershopProblem {
    public static void main(String[] args) throws InterruptedException {
        BarberShop shop = new BarberShop(4);
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            executor.submit(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        shop.barber();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            for (int i = 0; i < 10; i++) {
                executor.submit(() -> {
                    try {
                        shop.customer();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
                Thread.sleep(200);
            }
            Thread.sleep(10000);
            executor.shutdownNow();
        }
    }
}
