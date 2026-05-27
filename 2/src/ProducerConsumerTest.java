public class ProducerConsumerTest {

    static final int SIZE = 1000;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("ProducerConsumer (SIZE=" + SIZE + "):");
        Drop drop = new Drop();
        Thread prod = new Thread(new Producer(drop, SIZE));
        Thread cons = new Thread(new Consumer(drop, SIZE));
        prod.start();
        cons.start();
        prod.join();
        cons.join();
    }
}

class Drop {

    private int value;
    private boolean empty = true;

    public synchronized int take() throws InterruptedException {
        while (empty) wait();
        empty = true;
        notifyAll();
        return value;
    }

    public synchronized void put(int v) throws InterruptedException {
        while (!empty) wait();
        empty = false;
        value = v;
        notifyAll();
    }
}

class Producer implements Runnable {

    private final Drop drop;
    private final int[] data;

    Producer(Drop drop, int size) {
        this.drop = drop;
        data = new int[size];
        for (int i = 0; i < size; i++) data[i] = i + 1;
    }

    public void run() {
        try {
            for (int v : data) drop.put(v);
            drop.put(-1);
        } catch (InterruptedException ignored) {}
    }
}

class Consumer implements Runnable {

    private final Drop drop;
    private final int size;

    Consumer(Drop drop, int size) {
        this.drop = drop;
        this.size = size;
    }

    public void run() {
        try {
            long sum = 0;
            int count = 0;
            int v;
            while ((v = drop.take()) != -1) {
                sum += v;
                count++;
            }
            long expected = ((long) size * (size + 1)) / 2;
            System.out.println("received: " + count + " values");
            System.out.println("sum: " + sum + " expected: " + expected);
            System.out.println("correct: " + (sum == expected));
        } catch (InterruptedException ignored) {}
    }
}
