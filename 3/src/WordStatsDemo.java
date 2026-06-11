import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

class WordStats {

    final long count;
    final long sum;
    final double sumSq;
    final int min, max;

    WordStats(long count, long sum, double sumSq, int min, int max) {
        this.count = count;
        this.sum = sum;
        this.sumSq = sumSq;
        this.min = min;
        this.max = max;
    }

    static WordStats of(int len) {
        return new WordStats(1, len, (double) len * len, len, len);
    }

    static WordStats merge(WordStats a, WordStats b) {
        return new WordStats(a.count + b.count, a.sum + b.sum, a.sumSq + b.sumSq, Math.min(a.min, b.min), Math.max(a.max, b.max));
    }

    double mean() {
        return (double) sum / count;
    }

    double stddev() {
        double m = mean();
        return Math.sqrt(sumSq / count - m * m);
    }
}

class StatsTask extends RecursiveTask<WordStats> {

    static final int THRESHOLD = 1000;
    private final int[] lens;
    private final int lo, hi;

    StatsTask(int[] lens, int lo, int hi) {
        this.lens = lens;
        this.lo = lo;
        this.hi = hi;
    }

    @Override
    protected WordStats compute() {
        if (hi - lo <= THRESHOLD) {
            WordStats s = WordStats.of(lens[lo]);
            for (int i = lo + 1; i < hi; i++) s = WordStats.merge(s, WordStats.of(lens[i]));
            return s;
        }
        int mid = (lo + hi) / 2;
        StatsTask left = new StatsTask(lens, lo, mid);
        StatsTask right = new StatsTask(lens, mid, hi);
        left.fork();
        return WordStats.merge(left.join(), right.compute());
    }
}

public class WordStatsDemo {

    static int[] wordLengths(String path) throws IOException {
        String text = new String(Files.readAllBytes(Paths.get(path)));
        String[] tokens = text.trim().split("\\s+");
        int[] tmp = new int[tokens.length];
        int count = 0;
        for (String t : tokens) {
            int len = t.replaceAll("[^a-zA-Z]", "").length();
            if (len > 0) tmp[count++] = len;
        }
        return Arrays.copyOf(tmp, count);
    }

    static WordStats sequential(int[] lens) {
        WordStats s = WordStats.of(lens[0]);
        for (int i = 1; i < lens.length; i++) s = WordStats.merge(s, WordStats.of(lens[i]));
        return s;
    }

    static void printRow(String label, WordStats s, long ms) {
        System.out.printf("| %s | %d | %.2f | %.2f | %d | %d | %d |%n", label, s.count, s.mean(), s.stddev(), s.min, s.max, ms);
    }

    public static void main(String[] args) throws Exception {
        System.out.println("processors=" + Runtime.getRuntime().availableProcessors());

        String[] docs = { "docs/programming.txt", "docs/databases.txt", "docs/networks.txt", "docs/cooking.txt" };
        List<Integer> allLens = new ArrayList<>();
        for (String doc : docs) for (int l : wordLengths(doc)) allLens.add(l);
        int[] lens = new int[allLens.size()];
        for (int i = 0; i < lens.length; i++) lens[i] = allLens.get(i);

        ForkJoinPool pool = ForkJoinPool.commonPool();
        sequential(lens);
        pool.invoke(new StatsTask(lens, 0, lens.length));

        long t0 = System.nanoTime();
        WordStats seq = sequential(lens);
        long seqMs = (System.nanoTime() - t0) / 1_000_000;

        t0 = System.nanoTime();
        WordStats par = pool.invoke(new StatsTask(lens, 0, lens.length));
        long parMs = (System.nanoTime() - t0) / 1_000_000;

        System.out.println();
        System.out.println("Word stats, N=" + lens.length);
        System.out.println("| mode | mean | stddev | min | max | ms |");
        System.out.println("|---|---|---|---|---|---|");
        System.out.printf("| sequential | %.2f | %.2f | %d | %d | %d |%n", seq.mean(), seq.stddev(), seq.min, seq.max, seqMs);
        System.out.printf("| parallel   | %.2f | %.2f | %d | %d | %d |%n", par.mean(), par.stddev(), par.min, par.max, parMs);

        Random rng = new Random(42);
        int N = 2_000_000;
        int[] big = new int[N];
        for (int i = 0; i < N; i++) big[i] = 1 + rng.nextInt(15);

        sequential(big);
        pool.invoke(new StatsTask(big, 0, N));

        t0 = System.nanoTime();
        WordStats bigSeq = sequential(big);
        long bigSeqMs = (System.nanoTime() - t0) / 1_000_000;

        t0 = System.nanoTime();
        WordStats bigPar = pool.invoke(new StatsTask(big, 0, N));
        long bigParMs = (System.nanoTime() - t0) / 1_000_000;

        System.out.println();
        System.out.println("Word stats, N=" + N);
        System.out.println("| mode | mean | stddev | min | max | ms |");
        System.out.println("|---|---|---|---|---|---|");
        System.out.printf("| sequential | %.2f | %.2f | %d | %d | %d |%n", bigSeq.mean(), bigSeq.stddev(), bigSeq.min, bigSeq.max, bigSeqMs);
        System.out.printf("| parallel   | %.2f | %.2f | %d | %d | %d |%n", bigPar.mean(), bigPar.stddev(), bigPar.min, bigPar.max, bigParMs);
        System.out.printf("Speedup: %.2fx%n", (double) bigSeqMs / Math.max(bigParMs, 1));
    }
}
