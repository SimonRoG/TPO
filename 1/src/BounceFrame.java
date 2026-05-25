import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class BounceFrame extends JFrame {

    private BallCanvas canvas;
    public static final int WIDTH = 450;
    public static final int HEIGHT = 350;
    private JLabel pocketLabel = new JLabel("In pocket: 0");

    public BounceFrame() {
        this.setSize(WIDTH, HEIGHT);
        this.setTitle("Bounce programm");
        this.canvas = new BallCanvas();
        this.canvas.setBackground(new Color(0, 120, 0));
        this.canvas.setPocketLabel(pocketLabel);
        System.out.println("In Frame Thread name = " + Thread.currentThread().getName());
        Container content = this.getContentPane();
        content.add(this.canvas, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.lightGray);

        JButton buttonBlue = new JButton("+ Blue");
        JButton buttonRed = new JButton("+ Red");
        JButton buttonExp = new JButton("Experiment");
        JButton buttonJoin = new JButton("Join demo");
        JButton buttonStop = new JButton("Stop");

        // blue balls
        buttonBlue.addActionListener(
            new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    Ball b = new Ball(canvas, Color.BLUE);
                    canvas.add(b);
                    BallThread thread = new BallThread(b, canvas, Thread.MIN_PRIORITY);
                    thread.start();
                    System.out.println("Thread name = " + thread.getName());
                }
            }
        );

        // red balls
        buttonRed.addActionListener(
            new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    Ball b = new Ball(canvas, Color.RED);
                    canvas.add(b);
                    BallThread thread = new BallThread(b, canvas, Thread.MAX_PRIORITY);
                    thread.start();
                    System.out.println("Thread name = " + thread.getName());
                }
            }
        );

        // 20 blue balls, 1 red ball
        buttonExp.addActionListener(
            new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    int cx = canvas.getWidth() / 2;
                    int cy = canvas.getHeight() / 2;
                    for (int i = 0; i < 20; i++) {
                        Ball b = new Ball(canvas, Color.BLUE, cx, cy, 2, 2);
                        canvas.add(b);
                        new BallThread(b, canvas, Thread.MIN_PRIORITY).start();
                    }
                    Ball red = new Ball(canvas, Color.RED, cx, cy, 2, 2);
                    canvas.add(red);
                    new BallThread(red, canvas, Thread.MAX_PRIORITY).start();
                }
            }
        );

        // blue ball starts after red is pocketed
        buttonJoin.addActionListener(
            new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    Ball red = new Ball(canvas, Color.RED);
                    canvas.add(red);
                    BallThread redThread = new BallThread(red, canvas, Thread.NORM_PRIORITY);
                    redThread.start();
                    new Thread(() -> {
                        try {
                            redThread.join();
                        } catch (InterruptedException ex) {
                            return;
                        }
                        SwingUtilities.invokeLater(() -> {
                            Ball blue = new Ball(canvas, Color.BLUE);
                            canvas.add(blue);
                            new BallThread(blue, canvas, Thread.NORM_PRIORITY).start();
                        });
                    }).start();
                }
            }
        );

        buttonStop.addActionListener(
            new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    System.exit(0);
                }
            }
        );

        buttonPanel.add(buttonBlue);
        buttonPanel.add(buttonRed);
        buttonPanel.add(buttonExp);
        buttonPanel.add(buttonJoin);
        buttonPanel.add(pocketLabel);
        buttonPanel.add(buttonStop);
        content.add(buttonPanel, BorderLayout.SOUTH);
    }
}
