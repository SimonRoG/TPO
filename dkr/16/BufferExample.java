import java.util.concurrent.*;

public class BufferExample {

    public static void main(String[] args) {
        BlockingQueue<Integer> buffer = new ArrayBlockingQueue<>(5);
        Thread A = new Thread(() -> {
            try {
                int value = 0;
                while (true) {
                    buffer.put(value);
                    System.out.println("A added: " + value);
                    value++;
                    Thread.sleep(100);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        Thread B = new Thread(() -> {
            try {
                while (true) {
                    Integer value = buffer.take();
                    System.out.println("B removed: " + value);
                    Thread.sleep(150);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        Thread C = new Thread(() -> {
            try {
                while (true) {
                    Integer value = buffer.take();
                    System.out.println("C removed: " + value);
                    Thread.sleep(200);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        A.start();
        B.start();
        C.start();
    }
}
// Output:
// A added: 0
// B removed: 0
// A added: 1
// C removed: 1
// A added: 2
// B removed: 2
// A added: 3
// C removed: 3
// ...
