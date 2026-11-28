package pl.caseclient.util;

public final class Tps {
    private static long last = -1;
    private static final double[] BUF = new double[5];
    private static int n = 0, idx = 0;

    private Tps() {}

    public static synchronized void update() {
        long now = System.nanoTime();
        if (last > 0) {
            double sec = (now - last) / 1.0e9;
            double t = Math.max(0, Math.min(20.0, 20.0 / sec));
            BUF[idx] = t;
            idx = (idx + 1) % BUF.length;
            if (n < BUF.length) n++;
        }
        last = now;
    }

    public static synchronized double get() {
        if (n == 0) return -1;
        double s = 0;
        for (int i = 0; i < n; i++) s += BUF[i];
        return s / n;
    }

    public static synchronized void reset() { last = -1; n = 0; idx = 0; }
}
