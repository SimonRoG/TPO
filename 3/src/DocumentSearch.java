import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

class DocSearchTask extends RecursiveTask<List<String>> {

    private final List<String> paths;
    private final Set<String> keywords;
    private final int lo, hi;

    DocSearchTask(List<String> paths, Set<String> keywords, int lo, int hi) {
        this.paths = paths;
        this.keywords = keywords;
        this.lo = lo;
        this.hi = hi;
    }

    @Override
    protected List<String> compute() {
        if (hi - lo == 1) {
            try {
                String text = new String(Files.readAllBytes(Paths.get(paths.get(lo)))).toLowerCase();
                Set<String> words = new HashSet<>(Arrays.asList(text.split("[^a-z]+")));
                if (words.containsAll(keywords)) return Collections.singletonList(paths.get(lo));
            } catch (IOException ignored) {}
            return Collections.emptyList();
        }
        int mid = (lo + hi) / 2;
        DocSearchTask left = new DocSearchTask(paths, keywords, lo, mid);
        DocSearchTask right = new DocSearchTask(paths, keywords, mid, hi);
        left.fork();
        List<String> r = right.compute();
        List<String> l = left.join();
        List<String> result = new ArrayList<>(l);
        result.addAll(r);
        return result;
    }
}

public class DocumentSearch {

    static void search(ForkJoinPool pool, List<String> paths, String... kws) {
        Set<String> keywords = new LinkedHashSet<>(Arrays.asList(kws));
        List<String> result = pool.invoke(new DocSearchTask(paths, keywords, 0, paths.size()));
        List<String> names = new ArrayList<>();
        for (String p : result) names.add(Paths.get(p).getFileName().toString());
        System.out.printf("| %s | %s |%n", String.join(", ", kws), String.join(", ", names));
    }

    public static void main(String[] args) throws Exception {
        List<String> paths = Arrays.asList("docs/programming.txt", "docs/databases.txt", "docs/networks.txt", "docs/cooking.txt");
        ForkJoinPool pool = ForkJoinPool.commonPool();

        System.out.println();
        System.out.println("| keywords | found |");
        System.out.println("|---|---|");
        search(pool, paths, "algorithm", "data");
        search(pool, paths, "packet", "router");
        search(pool, paths, "recipe", "ingredient");
        search(pool, paths, "data", "network", "system");
    }
}
