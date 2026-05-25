import java.util.concurrent.locks.ReentrantLock;

class Counter {

    private int value;

    public void increment() {
        value++;
    }

    public void decrement() {
        value--;
    }

    public synchronized void incrementSync() {
        value++;
    }

    public synchronized void decrementSync() {
        value--;
    }

    public void incrementBlock() {
        synchronized (this) {
            value++;
        }
    }

    public void decrementBlock() {
        synchronized (this) {
            value--;
        }
    }

    private final ReentrantLock lock = new ReentrantLock();

    public void incrementLock() {
        lock.lock();
        try {
            value++;
        } finally {
            lock.unlock();
        }
    }

    public void decrementLock() {
        lock.lock();
        try {
            value--;
        } finally {
            lock.unlock();
        }
    }

    public void reset() {
        value = 0;
    }

    public int get() {
        return value;
    }
}

public class CounterDemo {

    static void test(Counter c, Runnable inc, Runnable dec) throws InterruptedException {
        c.reset();
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 100_000; i++) inc.run();
        });
        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 100_000; i++) dec.run();
        });
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        System.out.printf(" %d%n", c.get());
    }

    public static void main(String[] args) throws InterruptedException {
        Counter c = new Counter();
        System.out.print("unsynchronized:");
        test(c, c::increment, c::decrement);
        System.out.print("synchronized method:");
        test(c, c::incrementSync, c::decrementSync);
        System.out.print("synchronized block:");
        test(c, c::incrementBlock, c::decrementBlock);
        System.out.print("ReentrantLock:");
        test(c, c::incrementLock, c::decrementLock);
    }
}
