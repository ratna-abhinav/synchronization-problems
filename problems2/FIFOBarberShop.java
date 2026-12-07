package problems2;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

class BarberShop2 {

    private final Semaphore mutex;
    private final Semaphore customer;
    private final Queue<Semaphore> customerQueue;
    private final Semaphore customerDone;
    private final Semaphore barberDone;
    private int maxCapacity;
    private int curCustInShop;
    private AtomicInteger custId;

    public BarberShop2(int n) {
        maxCapacity = n;
        mutex = new Semaphore(1);
        customer = new Semaphore(0);
        customerQueue = new ArrayDeque<>();
        customerDone = new Semaphore(0);
        barberDone = new Semaphore(0);
        custId = new AtomicInteger(0);
    }

    public void barber() throws InterruptedException {
        customer.acquire();
        mutex.acquire();
        Semaphore custWaiting = customerQueue.poll();
        custWaiting.release();
        mutex.release();

        try {
            cutHair();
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
        Semaphore curCustWaiting = new Semaphore(0);
        int id = custId.getAndIncrement();
        mutex.acquire();
        if (curCustInShop == maxCapacity) {
            mutex.release();
            System.out.println("Customer " + id + " leaves as shop is Full :<");
            return;
        } else {
            customerQueue.add(curCustWaiting);
            curCustInShop++;
            mutex.release();
        }

        customer.release();
        curCustWaiting.acquire();   // customers are waiting on the bench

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


public class FIFOBarberShop {
    public static void main(String[] args) throws InterruptedException {
        BarberShop2 shop = new BarberShop2(4);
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
