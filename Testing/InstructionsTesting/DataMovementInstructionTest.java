package Testing.InstructionsTesting;

import Components.DataMemory;
import Components.RegisterFile;
import Instructions.DataMovementInstruction;
import Memory.MemoryInstructionSet;

public class DataMovementInstructionTest {
    private static int checks;

    public static void main(String[] args) {
        log("Testing: All operation codes can be constructed");
        for (MemoryInstructionSet opCode : MemoryInstructionSet.values()) {
            @SuppressWarnings("unused")
            DataMovementInstruction instruction = new DataMovementInstruction(opCode, 0, 1, 42);
        }
        log("All operation codes constructed successfully");
        expectIllegalArgument(() -> new DataMovementInstruction(null, 0, 1, 42),"null opcode");

        log("Testing: STORE writes memory and disables subsequent writes");
        RegisterFile registers = new RegisterFile(3);
        DataMemory memory = new DataMemory(4);
        new DataMovementInstruction(MemoryInstructionSet.INIT, 0, 0, 123).execute(registers, memory);
        new DataMovementInstruction(MemoryInstructionSet.INIT, 0, 1, 2).execute(registers, memory);

        new DataMovementInstruction(MemoryInstructionSet.STORE, 0, 1, 0).execute(registers, memory);

        memory.setReadAddress(2);
        check("STORE writes the source value to the selected memory address", memory.getReadData() == 123);

        memory.setReadAddress(3);
        int unchangedValue = memory.getReadData();
        memory.setWriteAddress(3);
        memory.setDataIn(456);
        memory.clock();
        check("STORE leaves data-memory writes disabled afterward", memory.getReadData() == unchangedValue);

        log("Testing: INIT debug output");
        String init = new DataMovementInstruction(MemoryInstructionSet.INIT, 0, 1, 42).toString();
        check("INIT toString includes its immediate", init.contains("immediate:42"));

        log("All DataMovementInstruction tests passed (" + checks + " checks).");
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
