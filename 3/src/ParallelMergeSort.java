import java.util.*;
import java.util.concurrent.*;

class MergeSortTask extends RecursiveAction {

    static final int THRESHOLD = 8192;
    private final int[] arr;
    private final int[] buf;
    private final int lo, hi;

    MergeSortTask(int[] arr, int[] buf, int lo, int hi) {
        this.arr = arr;
        this.buf = buf;
        this.lo = lo;
        this.hi = hi;
    }

    @Override
    protected void compute() {
        if (hi - lo <= THRESHOLD) {
            Arrays.sort(arr, lo, hi);
            return;
        }
        int mid = (lo + hi) / 2;
        invokeAll(new MergeSortTask(arr, buf, lo, mid), new MergeSortTask(arr, buf, mid, hi));
        merge(arr, buf, lo, mid, hi);
    }

    static void merge(int[] arr, int[] buf, int lo, int mid, int hi) {
        System.arraycopy(arr, lo, buf, lo, hi - lo);
        int i = lo,
            j = mid,
            k = lo;
        while (i < mid && j < hi) arr[k++] = buf[i] <= buf[j] ? buf[i++] : buf[j++];
        while (i < mid) arr[k++] = buf[i++];
    }
}

public class ParallelMergeSort {

    public static void main(String[] args) throws Exception {
        int N = 4_000_000;
        Random rng = new Random(0);
        int[] base = new int[N];
        for (int i = 0; i < N; i++) base[i] = rng.nextInt();
        int[] buf = new int[N];
        ForkJoinPool pool = ForkJoinPool.commonPool();

        int[] tmp = base.clone();
        Arrays.sort(tmp);
        tmp = base.clone();
        pool.invoke(new MergeSortTask(tmp, buf, 0, N));

        int[] seq = base.clone();
        long t0 = System.nanoTime();
        Arrays.sort(seq);
        long seqMs = (System.nanoTime() - t0) / 1_000_000;

        int[] par = base.clone();
        t0 = System.nanoTime();
        pool.invoke(new MergeSortTask(par, buf, 0, N));
        long parMs = (System.nanoTime() - t0) / 1_000_000;

        System.out.println();
        System.out.printf("Merge sort, N=%,d%n", N);
        System.out.println("| method | ms |");
        System.out.println("|---|---|");
        System.out.printf("| Arrays.sort | %d |%n", seqMs);
        System.out.printf("| ForkJoin    | %d |%n", parMs);
        System.out.println("Correct: " + Arrays.equals(seq, par));
        System.out.printf("Speedup: %.2fx%n", (double) seqMs / Math.max(parMs, 1));
    }
}
