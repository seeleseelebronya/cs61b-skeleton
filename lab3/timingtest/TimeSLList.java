package timingtest;
import edu.princeton.cs.algs4.Stopwatch;

/**
 * Created by hug.
 */
public class TimeSLList {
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
        timeGetLast();
    }

    public static void timeGetLast() {
        int[] Ns = {1000, 2000, 4000, 8000, 16000, 32000, 64000, 128000};
        int M = 10000;

        testData data = new testData(Ns);
        for (int i = 0, length = Ns.length; i < length; i += 1) {
            int N = Ns[i];
            SLList<Integer> testList = newSLList(N);

            Stopwatch sw = new Stopwatch();
            for (int j = 0; j < M; j += 1) {
                testList.getLast();
            }
            data.times.addLast(sw.elapsedTime());
            data.opCounts.addLast(M);
        }

        printTimingTable(data.Ns, data.times, data.opCounts);
    }

    /** Create a new SLList<Integer> with N elements */
    public static SLList<Integer> newSLList(int N) {
        SLList<Integer> newList = new SLList<>();
        for (int j = 0; j < N; j += 1) {
            newList.addLast(63);
        }
        return newList;
    }

    /** A data structure to store test data */
    public static class testData{
        public AList<Integer> Ns;
        public AList<Double> times;
        public AList<Integer> opCounts;

        /** Transform Ns from int[] to AList<Integer> */
        public testData(int[] Ns) {
            this.Ns = new AList<>();
            for (int i = 0, length = Ns.length; i < length; i += 1) {
                this.Ns.addLast(Ns[i]);
            }

            this.times = new AList<>();
            this.opCounts = new AList<>();
        }
    }
}
