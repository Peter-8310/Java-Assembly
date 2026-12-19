package Testing;

import Components.ArithmeticLogicUnit;
import Components.DataMemory;
import Components.RegisterFile;
import Instructions.ArithmeticInstruction;
import Instructions.DataMovementInstruction;
import Memory.MemoryInstructionSet;

public class ArithmeticInstructionTest {
    private static final ArithmeticLogicUnit alu = new ArithmeticLogicUnit();
    private static final RegisterFile registerFile = new RegisterFile(16);
    private static final DataMemory dataMemory = new DataMemory(256);
    private static int checks;

    public static void main(String[] args) {
        log("Testing: ADD");
        test(new ArithmeticInstruction(Components.Operator.ADD, 0, 1, 2), 0, 1, 12, 5, 2, 17);
        test(new ArithmeticInstruction(Components.Operator.ADD, 0, 1, 2), 0, 1,
                Integer.MAX_VALUE, 1, 2, Integer.MIN_VALUE);

        log("Testing: SUB");
        test(new ArithmeticInstruction(Components.Operator.SUB, 0, 1, 2), 0, 1, 12, 5, 2, 7);
        test(new ArithmeticInstruction(Components.Operator.SUB, 0, 1, 2), 0, 1, 0, 1, 2, -1);

        log("Testing: MUL, DIV, and MOD");
        test(new ArithmeticInstruction(Components.Operator.MUL, 0, 1, 2), 0, 1, -7, 6, 2, -42);
        test(new ArithmeticInstruction(Components.Operator.DIV, 0, 1, 2), 0, 1, 21, 3, 2, 7);
        test(new ArithmeticInstruction(Components.Operator.MOD, 0, 1, 2), 0, 1, 17, 5, 2, 2);

        log("Testing: bitwise operations");
        test(new ArithmeticInstruction(Components.Operator.AND, 0, 1, 2), 0, 1, 0xF0, 0xCC, 2, 0xC0);
        test(new ArithmeticInstruction(Components.Operator.OR, 0, 1, 2), 0, 1, 0xF0, 0x0C, 2, 0xFC);
        test(new ArithmeticInstruction(Components.Operator.NAND, 0, 1, 2), 0, 1, 0, 0, 2, -1);
        test(new ArithmeticInstruction(Components.Operator.NOR, 0, 1, 2), 0, 1, 0, 0, 2, -1);
        test(new ArithmeticInstruction(Components.Operator.XOR, 0, 1, 2), 0, 1, 0xAA, 0x55, 2, 0xFF);

        log("All arithmetic instruction tests passed (" + checks + " checks).");
    }

    private static void test(ArithmeticInstruction instruction, int addressA, int addressB, int valueA, int valueB, int outputAddress, int expectedValue){
        setUpRegister(addressA, addressB, valueA, valueB);
        testInstruction(instruction);
        checkRegister(outputAddress, expectedValue);
    }

    private static void setUpRegister(int addressA, int addressB, int valueA, int valueB){
        new DataMovementInstruction(MemoryInstructionSet.INIT, -1, addressA, valueA).execute(registerFile, dataMemory);
        new DataMovementInstruction(MemoryInstructionSet.INIT, -1, addressB, valueB).execute(registerFile, dataMemory);
    }

    private static void testInstruction(ArithmeticInstruction instruction) {
        instruction.execute(alu, registerFile);
    }

    private static void checkRegister(int registerToAddress, int expectedValue) {
        registerFile.setReadAddress1(registerToAddress);
        int outputValue = registerFile.getReadData1();
        check("register " + registerToAddress + " contains " + expectedValue, outputValue == expectedValue);
    }

    private static void check(String description, boolean passed) {
        checks++;
        if (!passed) {
            throw new AssertionError(description + " failed");
        }
        log("Check passed: " + description);
    }

    private static void log(String message) {
        System.out.println(message);
    }
}
