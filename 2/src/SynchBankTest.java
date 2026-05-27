import java.util.concurrent.locks.ReentrantLock;

public class SynchBankTest {

    static final int NACCOUNTS = 10;
    static final int INITIAL_BALANCE = 10000;
    static final int NTEST = 10_000;
    static final int RUN_MS = 3000;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("SynchBankTest:\n");
        System.out.println("Synchronized method:");
        run(new SyncMethodBank(NACCOUNTS, INITIAL_BALANCE));

        System.out.println("\nSynchronized block:");
        run(new SyncBlockBank(NACCOUNTS, INITIAL_BALANCE));

        System.out.println("\nReentrantLock:");
        run(new LockBank(NACCOUNTS, INITIAL_BALANCE));
    }

    static void run(AbstractBank bank) throws InterruptedException {
        Thread[] threads = new Thread[NACCOUNTS];
        for (int i = 0; i < NACCOUNTS; i++) {
            final int from = i;
            threads[i] = new Thread(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        int to = (int) (bank.size() * Math.random());
                        int amount = (int) ((INITIAL_BALANCE * Math.random()) / 1000);
                        bank.transfer(from, to, amount);
                        Thread.sleep(1);
                    }
                } catch (InterruptedException ignored) {}
            });
        }
        for (Thread t : threads) t.start();
        Thread.sleep(RUN_MS);
        for (Thread t : threads) t.interrupt();
        for (Thread t : threads) t.join();
    }
}

abstract class AbstractBank {

    protected final int[] accounts;
    protected long ntransacts = 0;

    AbstractBank(int n, int init) {
        accounts = new int[n];
        for (int i = 0; i < n; i++) accounts[i] = init;
    }

    abstract void transfer(int from, int to, int amount);

    void test() {
        int sum = 0;
        for (int a : accounts) sum += a;
        System.out.println("Transactions: " + ntransacts + " Sum: " + sum);
    }

    int size() {
        return accounts.length;
    }
}

class SyncMethodBank extends AbstractBank {

    SyncMethodBank(int n, int init) {
        super(n, init);
    }

    @Override
    public synchronized void transfer(int from, int to, int amount) {
        accounts[from] -= amount;
        accounts[to] += amount;
        ntransacts++;
        if (ntransacts % SynchBankTest.NTEST == 0) test();
    }
}

class SyncBlockBank extends AbstractBank {

    SyncBlockBank(int n, int init) {
        super(n, init);
    }

    @Override
    public void transfer(int from, int to, int amount) {
        synchronized (this) {
            accounts[from] -= amount;
            accounts[to] += amount;
            ntransacts++;
            if (ntransacts % SynchBankTest.NTEST == 0) test();
        }
    }
}

class LockBank extends AbstractBank {

    private final ReentrantLock lock = new ReentrantLock();

    LockBank(int n, int init) {
        super(n, init);
    }

    @Override
    public void transfer(int from, int to, int amount) {
        lock.lock();
        try {
            accounts[from] -= amount;
            accounts[to] += amount;
            ntransacts++;
            if (ntransacts % SynchBankTest.NTEST == 0) test();
        } finally {
            lock.unlock();
        }
    }
}
