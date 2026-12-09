package problems2;

import java.util.concurrent.Semaphore;

class SCP {
    private Semaphore santaMutex;
    private Semaphore signalReindeer;
    private Semaphore signalElves;
    private Semaphore elfMutex;
    private Semaphore mutex;
    private int elves;
    private int reindeers;

    public SCP() {
        santaMutex = new Semaphore(0);
        elfMutex = new Semaphore(1);
        signalReindeer = new Semaphore(0);
        signalElves = new Semaphore(0);
        mutex = new Semaphore(1);
        elves = 0;
        reindeers = 0;
    }

    public void executeSanta() throws InterruptedException {
        while (!Thread.currentThread().isInterrupted()) {
            santaMutex.acquire();
            mutex.acquire();
            if (reindeers == 9) {
                prepareSleigh();
                signalReindeer.release(9);
                reindeers = 0;
            } else if (elves == 3) {
                helpElves();
                signalElves.release(3);
            }
            mutex.release();
        }
    }

    public void executeElves() throws InterruptedException {
        elfMutex.acquire();
        mutex.acquire();
        elves++;
        if (elves == 3) {
            santaMutex.release();
        } else {
            elfMutex.release();
        }
        mutex.release();

        signalElves.acquire();
        getHelp();

        mutex.acquire();
        elves--;
        if (elves == 0) {
            elfMutex.release();
        }
        mutex.release();
    }

    public void executeReindeers() throws InterruptedException {
        mutex.acquire();
        reindeers++;
        if (reindeers == 9) {
            santaMutex.release();
        }
        mutex.release();

        signalReindeer.acquire();
        getHitched();
    }

    private void prepareSleigh() throws InterruptedException {
    }

    private void getHitched() throws InterruptedException {
    }

    private void getHelp() throws InterruptedException {
    }

    private void helpElves() throws InterruptedException {
    }
}

public class SantaClausProblem {
    public static void main(String[] args) {

    }
}
