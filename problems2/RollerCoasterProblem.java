package problems2;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.*;

class RollerCoaster {

    private int passengersCnt;
    private final int capacity;
    private final Semaphore mutex;
    private final Semaphore signalPassengersToBoard;
    private final Semaphore signalPassengersToUnboard;
    private final Semaphore signalCar;
    private final Semaphore carEmpty;
    private final Queue<Semaphore> carQueue;

    public RollerCoaster(int maxCapacity) {
        this.capacity = maxCapacity;
        mutex = new Semaphore(1);
        signalPassengersToBoard = new Semaphore(0);
        signalPassengersToUnboard = new Semaphore(0);
        signalCar = new Semaphore(0);
        carEmpty = new Semaphore(1);
        carQueue = new ArrayDeque<>(capacity);
    }

    public void executeCar() throws InterruptedException {
        while (!Thread.currentThread().isInterrupted()) {
            carEmpty.acquire();
            load();
            signalPassengersToBoard.release(capacity);
            signalCar.acquire();
            try {
                run();
            } finally {
                unload();
                signalPassengersToUnboard.release(capacity);
            }
        }
    }

    public void executePassengers(int id) throws InterruptedException {
        signalPassengersToBoard.acquire();
        Semaphore myTurn = new Semaphore(0);

        mutex.acquire();
        passengersCnt++;
        System.out.println("Passenger " + id + " boarded (count=" + passengersCnt + ")");
        if (carQueue.isEmpty()) {
            myTurn.release();
        }
        carQueue.offer(myTurn);
        if (passengersCnt == capacity) {
            signalCar.release();
        }
        mutex.release();
        signalPassengersToUnboard.acquire();
        myTurn.acquire();   // wait till its my turn to unboard

        mutex.acquire();
        passengersCnt--;
        carQueue.poll();

        System.out.println("Passenger " + id + " unboarded (count=" + passengersCnt + ")");
        if (carQueue.peek() != null) {
            carQueue.peek().release();
        }
        if (passengersCnt == 0) {
            carEmpty.release();
        }
        mutex.release();
    }

    public void load() throws InterruptedException {
    }

    public void unload() throws InterruptedException {
    }

    public void run() throws InterruptedException {
        System.out.println("Ride Started. Enjoy :)");
        Thread.sleep(500);
    }
}

public class RollerCoasterProblem {

    public static void main(String[] args) throws InterruptedException {
        RollerCoaster rc = new RollerCoaster(5);
        List<Runnable> passengers = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            int id = i + 1;
            passengers.add(() -> {
                try {
                    rc.executePassengers(id);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            executor.submit(() -> {
                try {
                    rc.executeCar();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            for (Runnable r : passengers) {
                executor.submit(r);
            }
            Thread.sleep(8000);
            executor.shutdownNow();
        }
    }
}