import java.io.*;

public class Main {

    public static void main(String[] args) throws Exception {
        PrintStream stdout = System.out;
        PrintStream file = new PrintStream("res/result.txt");
        System.setOut(file);

        WordStatsDemo.main(new String[0]);
        System.out.println();
        ParallelMergeSort.main(new String[0]);
        System.out.println();
        CommonWords.main(new String[0]);
        System.out.println();
        DocumentSearch.main(new String[0]);

        file.close();
        System.setOut(stdout);
    }
}
