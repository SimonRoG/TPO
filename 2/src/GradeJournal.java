import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.locks.ReentrantLock;

public class GradeJournal {

    static final String[] GROUP_NAMES = { "Group A", "Group B", "Group C" };
    static final int STUDENTS_PER_GROUP = 10;
    static final int WEEKS = 5;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("GradeJournal:");
        Journal journal = new Journal(GROUP_NAMES.length, STUDENTS_PER_GROUP, WEEKS);

        for (int week = 0; week < WEEKS; week++) {
            Thread lecturer = new Thread(new Grader(journal, 0, 2, week));
            Thread a1 = new Thread(new Grader(journal, 0, 0, week));
            Thread a2 = new Thread(new Grader(journal, 1, 1, week));
            Thread a3 = new Thread(new Grader(journal, 2, 2, week));
            for (Thread t : new Thread[] { lecturer, a1, a2, a3 }) t.start();
            for (Thread t : new Thread[] { lecturer, a1, a2, a3 }) t.join();
        }

        journal.printReport();
        journal.verify();
    }
}

class Journal {

    // [group][student][week]
    private final int[][][] grades;
    private final ReentrantLock[][] locks;
    final int groups;
    final int studentsPerGroup;
    final int weeks;

    Journal(int groups, int studentsPerGroup, int weeks) {
        this.groups = groups;
        this.studentsPerGroup = studentsPerGroup;
        this.weeks = weeks;
        grades = new int[groups][studentsPerGroup][weeks];
        for (int[][] g : grades) for (int[] s : g) Arrays.fill(s, -1);
        locks = new ReentrantLock[groups][studentsPerGroup];
        for (int g = 0; g < groups; g++) for (int s = 0; s < studentsPerGroup; s++) locks[g][s] = new ReentrantLock();
    }

    void setGrade(int group, int student, int week, int grade) {
        locks[group][student].lock();
        try {
            grades[group][student][week] = grade;
        } finally {
            locks[group][student].unlock();
        }
    }

    int getGrade(int group, int student, int week) {
        locks[group][student].lock();
        try {
            return grades[group][student][week];
        } finally {
            locks[group][student].unlock();
        }
    }

    void printReport() {
        System.out.println();
        for (int g = 0; g < groups; g++) {
            System.out.println(GradeJournal.GROUP_NAMES[g]);
            System.out.print("| student |");
            for (int w = 1; w <= weeks; w++) System.out.printf(" w%d |", w);
            System.out.println(" avg |");
            System.out.print("|---------|");
            for (int w = 0; w < weeks; w++) System.out.print("----|");
            System.out.println("------|");
            for (int s = 0; s < studentsPerGroup; s++) {
                System.out.printf("| %d |", s + 1);
                int total = 0;
                for (int w = 0; w < weeks; w++) {
                    int gr = grades[g][s][w];
                    System.out.printf(" %d |", gr);
                    total += gr;
                }
                System.out.printf(" %.1f |%n", (double) total / weeks);
            }
            System.out.println();
        }
    }

    void verify() {
        boolean ok = true;
        outer: for (int g = 0; g < groups; g++) for (int s = 0; s < studentsPerGroup; s++) for (int w = 0; w < weeks; w++) {
            int gr = grades[g][s][w];
            if (gr < 0 || gr > 100) {
                ok = false;
                break outer;
            }
        }
        System.out.println("grades valid: " + ok);
    }
}

class Grader implements Runnable {

    private final Journal journal;
    private final int fromGroup;
    private final int toGroup;
    private final int week;
    private final Random rng = new Random();

    Grader(Journal journal, int fromGroup, int toGroup, int week) {
        this.journal = journal;
        this.fromGroup = fromGroup;
        this.toGroup = toGroup;
        this.week = week;
    }

    public void run() {
        for (int g = fromGroup; g <= toGroup; g++) for (int s = 0; s < journal.studentsPerGroup; s++) journal.setGrade(g, s, week, 50 + rng.nextInt(51));
    }
}
