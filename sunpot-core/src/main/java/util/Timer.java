
package util;

public class Timer {

    // private fields -----------------------------------------------------------
    private Long startTime = null;
    private Long stopTime = null;

    // public methods -----------------------------------------------------------

    /**
     * Returns a formatted time string of the elapsed time. If the timer has not
     * been stopped, it will be stopped.
     *
     * @return Formated time String of expanded time. Format: s, min or h. If the
     * timer has not been started, {@link Double.NaN} is returned.
     */
    public String printTimeElapsed() {
        Double diff = timeElapsed();

        // seconds
        if (diff <= 60) {
            return String.format("%-1.2f s", diff);
        }

        // hours
        if (diff >= 3600) {
            Double hours = diff / 3600.;
            return String.format("%-1.2f h", hours);
        }

        // minutes
        Double mins = diff / 60.;
        return String.format("%-1.2f min", mins);
    }

    /**
     * Returns elapsed time in seconds. If the timer has not been stopped, it will
     * be stop.
     *
     * @return If the timer has not been started, {@link Double.NaN} is returned.
     */
    public Double timeElapsed() {
        // stop timer, if it has not been stopped before
        stop();

        // return NaN, if timer was not started
        if (startTime == null)
            return Double.NaN;

        // return time elapsed time
        Double diff = (stopTime.doubleValue() - startTime.doubleValue()) / 1000;
        return diff;
    }

    /**
     * Starts the timer and returns a new instance.
     *
     * @return New {@link Timer} object.
     */
    public static Timer getInstance() {
        Timer t = new Timer();
        t.start();
        return t;
    }

    /**
     * Starts the timer.
     */
    public void start() {
        startTime = System.currentTimeMillis();
    }

    // private methods ----------------------------------------------------------

    /**
     * Stops the timer.
     */
    private void stop() {
        stopTime = System.currentTimeMillis();
    }
}
