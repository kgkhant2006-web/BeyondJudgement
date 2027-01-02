package game.ui;

/**
 * Smooth 2D flight path through a sequence of local offset waypoints, using a Catmull-Rom spline
 * sampled into a dense arc-length table. Times are mapped linearly along the path length so the
 * raven keeps an even, natural speed. Pure Java with no JavaFX dependencies, so it is easy to
 * verify in isolation and reused by the raven controller for every flight.
 */
final class RavenFlightPath {
    private static final int SAMPLES_PER_SEGMENT = 24;

    private final double durationMs;
    private final double[] xs;
    private final double[] ys;
    private final double[] cumulative;
    private final double totalLength;

    private RavenFlightPath(double durationMs, double[] xs, double[] ys, double[] cumulative) {
        this.durationMs = durationMs;
        this.xs = xs;
        this.ys = ys;
        this.cumulative = cumulative;
        this.totalLength = cumulative[cumulative.length - 1];
    }

    /**
     * Builds a smooth path through the given (x, y) offset waypoints. At least two waypoints are
     * required; the first and last are reached exactly at t = 0 and t = durationMs.
     */
    static RavenFlightPath through(double[][] waypoints, double durationMs) {
        if (waypoints == null || waypoints.length < 2) {
            throw new IllegalArgumentException("at least two waypoints are required");
        }
        int n = waypoints.length;
        int sampleCount = (n - 1) * SAMPLES_PER_SEGMENT + 1;
        double[] xs = new double[sampleCount];
        double[] ys = new double[sampleCount];
        double[] cumulative = new double[sampleCount];

        int out = 0;
        for (int seg = 0; seg < n - 1; seg++) {
            double[] p0 = waypoints[Math.max(0, seg - 1)];
            double[] p1 = waypoints[seg];
            double[] p2 = waypoints[seg + 1];
            double[] p3 = waypoints[Math.min(n - 1, seg + 2)];
            for (int s = 0; s < SAMPLES_PER_SEGMENT; s++) {
                double t = s / (double) SAMPLES_PER_SEGMENT;
                double t2 = t * t;
                double t3 = t2 * t;
                double x = 0.5 * ((2 * p1[0]) + (-p0[0] + p2[0]) * t
                        + (2 * p0[0] - 5 * p1[0] + 4 * p2[0] - p3[0]) * t2
                        + (-p0[0] + 3 * p1[0] - 3 * p2[0] + p3[0]) * t3);
                double y = 0.5 * ((2 * p1[1]) + (-p0[1] + p2[1]) * t
                        + (2 * p0[1] - 5 * p1[1] + 4 * p2[1] - p3[1]) * t2
                        + (-p0[1] + 3 * p1[1] - 3 * p2[1] + p3[1]) * t3);
                xs[out] = x;
                ys[out] = y;
                if (out > 0) {
                    cumulative[out] = cumulative[out - 1]
                            + Math.hypot(xs[out] - xs[out - 1], ys[out] - ys[out - 1]);
                }
                out++;
            }
        }
        xs[out] = waypoints[n - 1][0];
        ys[out] = waypoints[n - 1][1];
        cumulative[out] = cumulative[out - 1]
                + Math.hypot(xs[out] - xs[out - 1], ys[out] - ys[out - 1]);
        return new RavenFlightPath(Math.max(1.0, durationMs), xs, ys, cumulative);
    }

    double durationMs() { return durationMs; }
    double totalLength() { return totalLength; }

    double xAt(double ms) { return sample(ms, xs); }
    double yAt(double ms) { return sample(ms, ys); }

    /** Horizontal velocity sign over a small window around {@code ms} (for choosing facing). */
    double vxAt(double ms) {
        double a = Math.max(0.0, Math.min(durationMs, ms - 30.0));
        double b = Math.max(0.0, Math.min(durationMs, ms + 30.0));
        return xAt(b) - xAt(a);
    }

    private double sample(double ms, double[] values) {
        if (ms <= 0) return values[0];
        if (ms >= durationMs) return values[values.length - 1];
        double distance = totalLength * (ms / durationMs);
        int lo = 0, hi = cumulative.length - 1;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (cumulative[mid] < distance) lo = mid + 1; else hi = mid;
        }
        if (lo == 0) return values[0];
        double d0 = cumulative[lo - 1], d1 = cumulative[lo];
        double f = d1 - d0 > 1e-9 ? (distance - d0) / (d1 - d0) : 0.0;
        return values[lo - 1] + (values[lo] - values[lo - 1]) * f;
    }
}
