package Testing.ComponentsTesting;

import Components.RegisterFile;

public class RegisterFileTest {
    private static int checks;
    private static final RegisterFile registers = new RegisterFile(3);

    public static void main(String[] args) {
        log("Testing: Constructor validation");
        expectIllegalArgument(() -> new RegisterFile(0), "zero register count");
        expectIllegalArgument(() -> new RegisterFile(-1), "negative register count");

        
        int initial0 = readRegister(registers, 0);
        int initial1 = readRegister(registers, 1);
        int initial2 = readRegister(registers, 2);

        log("Testing: Initial reads and read ports");
        registers.setReadAddress1(0);
        registers.setReadAddress2(2);
        check("read port 1 selects register 0", registers.getReadData1() == initial0);
        check("read port 2 selects register 2", registers.getReadData2() == initial2);
        registers.setReadAddress1(1);
        registers.setReadAddress2(1);
        check("both read ports can select the same register",
                registers.getReadData1() == initial1 && registers.getReadData2() == initial1);

        log("Testing: Writes happen only on clock");
        int value1 = initial1 ^ 0x13579BDF;
        registers.setWriteAddress(1);
        registers.setDataIn(value1);
        registers.clock();
        check("write disabled leaves register unchanged", readRegister(registers, 1) == initial1);

        registers.setWriteEnable(true);
        registers.setDataIn(value1);
        check("data is not written before clock", readRegister(registers, 1) == initial1);
        registers.clock();
        check("enabled write updates selected register", readRegister(registers, 1) == value1);

        log("Testing: Writes are isolated and can be disabled");
        int value0 = initial0 ^ 0x2468ACE0;
        registers.setWriteAddress(0);
        registers.setDataIn(value0);
        registers.clock();
        check("write updates register 0", readRegister(registers, 0) == value0);
        check("write to register 0 preserves register 1", readRegister(registers, 1) == value1);

        registers.setWriteEnable(false);
        registers.setWriteAddress(2);
        int value2 = initial2 ^ 0x55AA55AA;
        registers.setDataIn(value2);
        registers.clock();
        check("disabling writes prevents updates", readRegister(registers, 2) == initial2);

        log("Testing: Address validation");
        expectIllegalArgument(() -> registers.setReadAddress1(-1), "negative read address 1");
        expectIllegalArgument(() -> registers.setReadAddress1(3), "read address 1 at register count");
        expectIllegalArgument(() -> registers.setReadAddress2(-1), "negative read address 2");
        expectIllegalArgument(() -> registers.setReadAddress2(3), "read address 2 at register count");
        expectIllegalArgument(() -> registers.setWriteAddress(-1), "negative write address");
        expectIllegalArgument(() -> registers.setWriteAddress(3), "write address at register count");

        log("All RegisterFile tests passed (" + checks + " checks).");
    }

    private static int readRegister(RegisterFile registers, int address) {
        registers.setReadAddress1(address);
        return registers.getReadData1();
    }

    private static void expectIllegalArgument(Runnable action, String description) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            checks++;
            log(description + " correctly threw IllegalArgumentException");
            return;
        }

        throw new AssertionError(description + " did not throw IllegalArgumentException");
    }

    private static void check(String description, boolean passed) {
        checks++;
        if (!passed) {
            throw new AssertionError(description + " failed");
        }
    }

    private static void log(String message) {
        System.out.println(message);
    }
}
