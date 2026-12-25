package Testing.ComponentsTesting;

import Chip.DisplayDriver;
import Misc.VideoDisplay;

public class DisplayDriverTest {
    public static void main(String[] args) {
        testStatusControlsMonitor();
        testStatusBeforeMonitorConnection();
        System.out.println("All display status tests passed");
    }

    private static void testStatusControlsMonitor() {
        DisplayDriver driver = new DisplayDriver();
        TestDisplay monitor = new TestDisplay();
        driver.setReadAddress(10);
        check(driver.getReadData() == 0, "Display should start off");

        driver.connectMonitor(monitor);
        check(monitor.offCalls == 1, "Connecting an off display should keep the monitor off");

        writeStatus(driver, 1);
        check(driver.getReadData() == 1, "Status should report on after writing 1");
        check(monitor.onCalls == 1, "Writing 1 should turn the monitor on");

        writeStatus(driver, 0);
        check(driver.getReadData() == 0, "Status should report off after writing 0");
        check(monitor.offCalls == 2, "Writing 0 should turn the monitor off");

        writeStatus(driver, 2);
        check(driver.getReadData() == 0, "Non-1 status values should report off");
        check(monitor.offCalls == 3, "Non-1 status values should keep the monitor off");
    }

    private static void testStatusBeforeMonitorConnection() {
        DisplayDriver driver = new DisplayDriver();
        TestDisplay monitor = new TestDisplay();

        writeStatus(driver, 1);
        driver.setReadAddress(10);
        check(driver.getReadData() == 1, "Status should be retained before monitor connection");

        driver.connectMonitor(monitor);
        check(monitor.onCalls == 1, "A newly connected monitor should inherit the on status");
    }

    private static void writeStatus(DisplayDriver driver, int value) {
        driver.setWriteAddress(10);
        driver.setDataIn(value);
        driver.setWriteEnable(true);
        driver.clock();
        driver.setWriteEnable(false);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static class TestDisplay implements VideoDisplay {
        private int onCalls;
        private int offCalls;

        @Override
        public void onFrameReady() {}

        @Override
        public void on() {
            onCalls++;
        }

        @Override
        public void off() {
            offCalls++;
        }
    }
}
