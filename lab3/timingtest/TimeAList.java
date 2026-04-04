package timingtest;
import edu.princeton.cs.algs4.Stopwatch;

/**
 * Created by hug.
 */
public class TimeAList {
    private static void printTimingTable(AList<Integer> Ns, AList<Double> times, AList<Integer> opCounts) {
        System.out.printf("%12s %12s %12s %12s\n", "N", "time (s)", "# ops", "microsec/op");
        System.out.printf("------------------------------------------------------------\n");
        for (int i = 0; i < Ns.size(); i += 1) {
            int N = Ns.get(i);
            double time = times.get(i);
            int opCount = opCounts.get(i);
            double timePerOp = time / opCount * 1e6;
            System.out.printf("%12d %12.2f %12d %12.2f\n", N, time, opCount, timePerOp);
        }
    }

    public static void main(String[] args) {
        timeAListConstruction();
    }

    public static void timeAListConstruction() {
        int[] Ns = {1000, 2000, 4000, 8000, 16000, 32000, 64000, 128000, 10000000};
        testDataOfALists data = new testDataOfALists(Ns);

        for (int i = 0, length = Ns.length; i < length; i += 1) {
            int N = Ns[i];
            data.times.addLast(testTimeInSecs(N));
            data.opCounts.addLast(N);
        }

        printTimingTable(data.Ns, data.times, data.opCounts);
    }

    /** A data structure to store test data */
    public static class testDataOfALists {
        public AList<Integer> Ns;
        public AList<Double> times;
        public AList<Integer> opCounts;

        /** Transform Ns from int[] to AList<Integer> */
        public testDataOfALists(int[] Ns) {
            this.Ns = new AList<>();
            for (int i = 0, length = Ns.length; i < length; i += 1) {
                this.Ns.addLast(Ns[i]);
            }

            this.times = new AList<>();
            this.opCounts = new AList<>();
        }
    }

    /** Return time in seconds to add N elements to AList */
    public static double testTimeInSecs(int N) {
        AList<Integer> testList = new AList<>();
        Stopwatch sw = new Stopwatch();
        for (int i = 0; i < N; i += 1) {
            testList.addLast(63);
        }
        return sw.elapsedTime();
    }
}
