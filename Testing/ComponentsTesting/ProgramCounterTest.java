package Testing.ComponentsTesting;

import Components.ProgramCounter;
import java.util.Random;
import java.util.random.RandomGenerator;

public class ProgramCounterTest {
    private static final ProgramCounter PROGRAM_COUNTER = new ProgramCounter(0);

    public static void main(String[] args) {
        Random generator = Random.from(RandomGenerator.getDefault());
        for (int counter = 0; counter < 1000; counter++) {
            int address = generator.nextInt();
            check(address);
        }
        System.out.println("All 1000 ProgramCounter tests passed.");
    }

    private static void check(int address) {
        log("Testing for address: " + address + ", expecting: " + (address + 1));
        PROGRAM_COUNTER.setAddress(address);
        PROGRAM_COUNTER.clock();

        int fetched = PROGRAM_COUNTER.fetchAndIncrement();
        if (fetched != address) {
            throw new AssertionError("Expected fetch " + address + ", got " + fetched);
        }

        PROGRAM_COUNTER.clock();
        int nextAddress = PROGRAM_COUNTER.getAddress();
        if (nextAddress != address + 1) {
            throw new AssertionError("Expected next PC " + (address + 1) + ", got " + nextAddress);
        }
        log("Test passed for " + address);
    }
    public static void log(String message){
        System.out.println(message);
    }
}
