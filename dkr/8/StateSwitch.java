public class StateSwitch {

    static final int SEC = 100;
    static final Object lock = new Object();
    static String state = "s";

    public static void main(String[] args) {
        Thread A = new Thread(() -> {
            try {
                while (true) {
                    Thread.sleep(SEC);
                    synchronized (lock) {
                        state = state.equals("s") ? "z" : "s";
                        lock.notifyAll();
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        Thread B = new Thread(() -> {
            try {
                while (true) {
                    synchronized (lock) {
                        while (!state.equals("s")) lock.wait();
                    }
                    for (int i = SEC; i >= 0; i--) {
                        synchronized (lock) {
                            if (state.equals("z")) break;
                        }
                        System.out.println(i);
                        Thread.sleep(1);
                    }
                    synchronized (lock) {
                        while (!state.equals("z")) lock.wait();
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        A.start();
        B.start();
    }
}
// Output:
// 100
// 99
// 98
// 97
// 96
// 95
// 94
// 93
// 92
// 91
// 90
// ...
