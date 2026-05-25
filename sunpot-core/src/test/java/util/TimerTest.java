package util;

import org.junit.Assert;
import org.junit.Test;


/**
 * Basic test of {@link Timer} class for exceptions.
 */
public class TimerTest {

    @Test
    public void timerTest() {
        Timer t = Timer.getInstance();

        // sleep 1.5s
        Thread trd = new Thread(new Runnable() {
            @Override
            public void run() {

                while (true) {
                    if (Thread.interrupted()) {
                        break;
                    }
                }
            }
        }, "timer-test");
        trd.start();
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        trd.interrupt();

        Assert.assertEquals(1.5, t.timeElapsed(), 0.1);

        // ------------------------------------------------------------------------
        Timer tt = new Timer();
        Assert.assertEquals(Double.NaN, tt.timeElapsed(), 0);

        tt.start();

        // sleep 1.5s
        Thread trd2 = new Thread(new Runnable() {
            @Override
            public void run() {

                while (true) {
                    if (Thread.interrupted()) {
                        break;
                    }
                }
            }
        }, "timer-test");
        trd2.start();
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        trd2.interrupt();

        Assert.assertEquals(1.5, tt.timeElapsed(), 0.1);

        // sleep 1.5s
        Thread trd3 = new Thread(new Runnable() {
            @Override
            public void run() {

                while (true) {
                    if (Thread.interrupted()) {
                        break;
                    }
                }
            }
        }, "timer-test");
        trd3.start();
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        trd3.interrupt();

        System.out.println(tt.timeElapsed());
        Assert.assertEquals(3., tt.timeElapsed(), 0.1);

        // sleep .5s
        Thread trd4 = new Thread(new Runnable() {
            @Override
            public void run() {

                while (true) {
                    if (Thread.interrupted()) {
                        break;
                    }
                }
            }
        }, "timer-test");
        trd4.start();
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        trd4.interrupt();

        Assert.assertEquals(3.5, tt.timeElapsed(), 0.1);
    }
}
