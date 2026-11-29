package problems;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

class Agent2 {

    public Semaphore tobacco;
    public Semaphore match;
    public Semaphore paper;

    public Agent2() {
        this.tobacco = new Semaphore(0, true);
        this.match = new Semaphore(0, true);
        this.paper = new Semaphore(0, true);
    }

    public void agentA() throws InterruptedException {
        tobacco.release();
        match.release();
    }

    public void agentB() throws InterruptedException {
        tobacco.release();
        paper.release();
    }

    public void agentC() throws InterruptedException {
        paper.release();
        match.release();
    }
}

class Pushers2 {

    public Semaphore tobaccoSmokerCanStart;
    public Semaphore matchSmokerCanStart;
    public Semaphore paperSmokerCanStart;

    private final Semaphore agentCreatedTobacco;
    private final Semaphore agentCreatedMatch;
    private final Semaphore agentCreatedPaper;

    private final Semaphore mutex;
    private int tobaccoAvailable = 0;
    private int matchAvailable = 0;
    private int paperAvailable = 0;

    public Pushers2(Agent2 agent) {
        this.tobaccoSmokerCanStart = new Semaphore(0, true);
        this.matchSmokerCanStart = new Semaphore(0, true);
        this.paperSmokerCanStart = new Semaphore(0, true);
        this.mutex = new Semaphore(1, true);
        this.agentCreatedTobacco = agent.tobacco;
        this.agentCreatedMatch = agent.match;
        this.agentCreatedPaper = agent.paper;
    }

    public void pusherA() throws InterruptedException {
        agentCreatedTobacco.acquire();
        String log;
        try {
            mutex.acquire();
            try {
                if (matchAvailable > 0) {
                    matchAvailable--;
                    paperSmokerCanStart.release();
                    log = "Pusher A signalled Paper smoker. Match left = " + matchAvailable;
                } else if (paperAvailable > 0) {
                    paperAvailable--;
                    matchSmokerCanStart.release();
                    log = "Pusher A signalled Match smoker. Paper left = " + paperAvailable;
                } else {
                    tobaccoAvailable++;
                    log = "Pusher A stored tobacco. Tobacco available = " + tobaccoAvailable;
                }
            } finally {
                mutex.release();
            }
        } catch (InterruptedException e) {
            agentCreatedTobacco.release();
            throw e;
        }
        System.out.println(log);
    }

    public void pusherB() throws InterruptedException {
        agentCreatedMatch.acquire();
        String log;
        try {
            mutex.acquire();
            try {
                if (tobaccoAvailable > 0) {
                    tobaccoAvailable--;
                    paperSmokerCanStart.release();
                    log = "Pusher B signalled Paper smoker. Tobacco left = " + tobaccoAvailable;
                } else if (paperAvailable > 0) {
                    paperAvailable--;
                    tobaccoSmokerCanStart.release();
                    log = "Pusher B signalled Tobacco smoker. Paper left = " + paperAvailable;
                } else {
                    matchAvailable++;
                    log = "Pusher B stored match. Match available = " + matchAvailable;
                }
            } finally {
                mutex.release();
            }
        } catch (InterruptedException e) {
            agentCreatedMatch.release();
            throw e;
        }
        System.out.println(log);
    }


    public void pusherC() throws InterruptedException {
        agentCreatedPaper.acquire();
        String log;
        try {
            mutex.acquire();
            try {
                if (tobaccoAvailable > 0) {
                    tobaccoAvailable--;
                    matchSmokerCanStart.release();
                    log = "Pusher C signalled Match smoker. Tobacco left = " + tobaccoAvailable;
                } else if (matchAvailable > 0) {
                    matchAvailable--;
                    tobaccoSmokerCanStart.release();
                    log = "Pusher C signalled Tobacco smoker. Match left = " + matchAvailable;
                } else {
                    paperAvailable++;
                    log = "Pusher C stored paper. Paper available = " + paperAvailable;
                }
            } finally {
                mutex.release();
            }
        } catch (InterruptedException e) {
            agentCreatedPaper.release();
            throw e;
        }
        System.out.println(log);
    }
}

class Smokers2 {

    private final Semaphore tobaccoSmokerCanStart;
    private final Semaphore matchSmokerCanStart;
    private final Semaphore paperSmokerCanStart;

    public Smokers2(Pushers2 pusher) {
        this.tobaccoSmokerCanStart = pusher.tobaccoSmokerCanStart;
        this.matchSmokerCanStart = pusher.matchSmokerCanStart;
        this.paperSmokerCanStart = pusher.paperSmokerCanStart;
    }

    public void smokerWithTobacco() throws InterruptedException {
        tobaccoSmokerCanStart.acquire();
        makeCigarettes();
        System.out.println("Tobacco smoker is smoking it :<");
    }

    public void smokerWithMatch() throws InterruptedException {
        matchSmokerCanStart.acquire();
        makeCigarettes();
        System.out.println("Match smoker is smoking it :<");
    }

    public void smokerWithPaper() throws InterruptedException {
        paperSmokerCanStart.acquire();
        makeCigarettes();
        System.out.println("Paper smoker is smoking it :<");
    }

    public void makeCigarettes() throws InterruptedException {
        Thread.sleep(10);
        System.out.println("Cigarettes created :<");
    }
}


public class GeneralizedSmokers {
    public static void main(String[] args) throws InterruptedException {
        Agent2 agent = new Agent2();
        Pushers2 pushers = new Pushers2(agent);
        Smokers2 smokers = new Smokers2(pushers);

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            executor.submit(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        agent.agentA();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            executor.submit(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        agent.agentB();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            executor.submit(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        agent.agentC();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });

            executor.submit(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        pushers.pusherA();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            executor.submit(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        pushers.pusherB();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            executor.submit(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        pushers.pusherC();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });

            executor.submit(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        smokers.smokerWithTobacco();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            executor.submit(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        smokers.smokerWithMatch();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            executor.submit(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        smokers.smokerWithPaper();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });

            Thread.sleep(100);
            executor.shutdownNow();
        }
    }
}
