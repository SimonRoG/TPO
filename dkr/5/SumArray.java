import java.util.*;
import java.util.concurrent.*;

public class SumArray {

    public static void main(String[] args) throws Exception {
        int[] arr = new int[10000];
        for (int i = 0; i < arr.length; i++) arr[i] = (int) (Math.random() * 100);

        ExecutorService pool = Executors.newFixedThreadPool(4);
        List<Future<Integer>> results = new ArrayList<>();

        int tasks = 100;
        int part = arr.length / tasks;

        for (int t = 0; t < tasks; t++) {
            int start = t * part;
            int end = (t == tasks - 1) ? arr.length : start + part;
            results.add(
                pool.submit(() -> {
                    int sum = 0;
                    for (int i = start; i < end; i++) {
                        sum += arr[i];
                    }
                    return sum;
                })
            );
        }

        int total = 0;
        for (Future<Integer> f : results) total += f.get();

        pool.shutdown();
        System.out.println("Sum = " + total);
        // Output: Sum = 494588
    }
}
