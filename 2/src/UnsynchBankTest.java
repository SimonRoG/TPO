public class UnsynchBankTest {

    public static final int NACCOUNTS = 10;
    public static final int INITIAL_BALANCE = 10000;
    static final int RUN_MS = 2000;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("UnsynchBankTest:");
        Bank b = new Bank(NACCOUNTS, INITIAL_BALANCE);
        Thread[] threads = new Thread[NACCOUNTS];
        for (int i = 0; i < NACCOUNTS; i++) {
            threads[i] = new TransferThread(b, i, INITIAL_BALANCE);
            threads[i].setPriority(Thread.NORM_PRIORITY + (i % 2));
            threads[i].start();
        }
        Thread.sleep(RUN_MS);
        for (Thread t : threads) t.interrupt();
        for (Thread t : threads) t.join();
    }
}

class Bank {

    public static final int NTEST = 10000;
    private final int[] accounts;
    private long ntransacts = 0;

    public Bank(int n, int initialBalance) {
        accounts = new int[n];
        int i;
        for (i = 0; i < accounts.length; i++) accounts[i] = initialBalance;
        ntransacts = 0;
    }

    public void transfer(int from, int to, int amount) throws InterruptedException {
        accounts[from] -= amount;
        accounts[to] += amount;
        ntransacts++;
        if (ntransacts % NTEST == 0) test();
    }

    public void test() {
        int sum = 0;
        for (int i = 0; i < accounts.length; i++) sum += accounts[i];
        System.out.println("Transactions: " + ntransacts + " Sum: " + sum);
    }

    public int size() {
        return accounts.length;
    }
}

class TransferThread extends Thread {

    private Bank bank;
    private int fromAccount;
    private int maxAmount;
    private static final int REPS = 1000;

    public TransferThread(Bank b, int from, int max) {
        bank = b;
        fromAccount = from;
        maxAmount = max;
    }

    public void run() {
        try {
            while (!interrupted()) {
                for (int i = 0; i < REPS; i++) {
                    int toAccount = (int) (bank.size() * Math.random());
                    int amount = (int) ((maxAmount * Math.random()) / REPS);
                    bank.transfer(fromAccount, toAccount, amount);
                    Thread.sleep(1);
                }
            }
        } catch (InterruptedException e) {}
    }
}
