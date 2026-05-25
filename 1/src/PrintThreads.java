public class PrintThreads {

    private static volatile boolean dashTurn = true;
    private static final Object LOCK = new Object();

    public static void main(String[] args) throws InterruptedException {
        System.out.println("unsynchronized:");
        unsynchronized();
        System.out.println("\nalternating:");
        dashTurn = true;
        alternating();
    }

    // two threads run freely - output order is non-deterministic
    static void unsynchronized() throws InterruptedException {
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 100; i++) System.out.print("-");
        });
        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 100; i++) System.out.print("|");
        });
        t1.start();
        t2.start();
        t1.join();
        t2.join();
    }

    // wait/notify enforces -|-|-| alternation
    static void alternating() throws InterruptedException {
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                synchronized (LOCK) {
                    while (!dashTurn) {
                        try {
                            LOCK.wait();
                        } catch (InterruptedException e) {
                            return;
                        }
                    }
                    System.out.print("-");
                    dashTurn = false;
                    LOCK.notifyAll();
                }
            }
        });
        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                synchronized (LOCK) {
                    while (dashTurn) {
                        try {
                            LOCK.wait();
                        } catch (InterruptedException e) {
                            return;
                        }
                    }
                    System.out.print("|");
                    dashTurn = true;
                    LOCK.notifyAll();
                }
            }
        });
        t1.start();
        t2.start();
        t1.join();
        t2.join();
    }
}
