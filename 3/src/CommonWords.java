import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

class CommonWordsTask extends RecursiveTask<Set<String>> {

    private final List<Set<String>> sets;
    private final int lo, hi;

    CommonWordsTask(List<Set<String>> sets, int lo, int hi) {
        this.sets = sets;
        this.lo = lo;
        this.hi = hi;
    }

    @Override
    protected Set<String> compute() {
        if (hi - lo == 1) return new HashSet<>(sets.get(lo));
        int mid = (lo + hi) / 2;
        CommonWordsTask left = new CommonWordsTask(sets, lo, mid);
        CommonWordsTask right = new CommonWordsTask(sets, mid, hi);
        left.fork();
        Set<String> r = right.compute();
        Set<String> l = left.join();
        l.retainAll(r);
        return l;
    }
}

public class CommonWords {

    static Set<String> wordSet(String path) throws IOException {
        String text = new String(Files.readAllBytes(Paths.get(path))).toLowerCase();
        Set<String> set = new HashSet<>();
        for (String w : text.split("[^a-z]+")) if (w.length() >= 4) set.add(w);
        return set;
    }

    public static void main(String[] args) throws Exception {
        String[] paths = { "docs/programming.txt", "docs/databases.txt", "docs/networks.txt" };
        List<Set<String>> sets = new ArrayList<>();
        System.out.println();
        System.out.println("| document | unique words |");
        System.out.println("|---|---|");
        for (String p : paths) {
            Set<String> ws = wordSet(p);
            sets.add(ws);
            System.out.printf("| %s | %d |%n", Paths.get(p).getFileName(), ws.size());
        }

        ForkJoinPool pool = ForkJoinPool.commonPool();
        Set<String> common = pool.invoke(new CommonWordsTask(sets, 0, sets.size()));

        List<String> sorted = new ArrayList<>(common);
        Collections.sort(sorted);
        System.out.println("Common (" + sorted.size() + "): " + String.join(", ", sorted));
    }
}
