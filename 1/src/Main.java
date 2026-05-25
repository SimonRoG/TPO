import java.io.*;
import javax.swing.*;

public class Main {
    public static void main(String[] args) throws Exception {
        // output -> file
        PrintStream stdout = System.out;
        PrintStream file = new PrintStream("res/result.txt");
        System.setOut(file);

        PrintThreads.main(new String[0]);
        System.out.println();
        CounterDemo.main(new String[0]);

        file.close();
        System.setOut(stdout);

        // gui
        System.out.println("Thread name = " + Thread.currentThread().getName());
        SwingUtilities.invokeLater(() -> {
            BounceFrame frame = new BounceFrame();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }
}
