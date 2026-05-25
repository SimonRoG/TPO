public class BallThread extends Thread {

    private Ball b;
    private BallCanvas canvas;

    public BallThread(Ball ball, BallCanvas canvas) {
        this(ball, canvas, Thread.NORM_PRIORITY);
    }

    public BallThread(Ball ball, BallCanvas canvas, int priority) {
        this.b = ball;
        this.canvas = canvas;
        this.setPriority(priority);
    }

    @Override
    public void run() {
        try {
            while (b.move()) {
                System.out.println("Thread name = " + Thread.currentThread().getName());
                Thread.sleep(5);
            }
        } catch (InterruptedException ex) {}
        canvas.remove(b);
    }
}
