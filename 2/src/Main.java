import java.io.*;

public class Main {

    public static void main(String[] args) throws Exception {
        PrintStream stdout = System.out;
        PrintStream file = new PrintStream("res/result.txt");
        System.setOut(file);

        UnsynchBankTest.main(new String[0]);
        System.out.println();
        SynchBankTest.main(new String[0]);
        System.out.println();
        ProducerConsumerTest.main(new String[0]);
        System.out.println();
        GradeJournal.main(new String[0]);

        file.close();
        System.setOut(stdout);
        System.out.println("Done. Results written to res/result.txt");
    }
}
