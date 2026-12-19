package Testing.ComponentsTesting;

import Components.InstructionMemory;
import Instructions.ArithmeticInstruction;
import Instructions.DataMovementInstruction;
import Instructions.Instruction;
import Misc.MemoryInstructionSet;
import Misc.Operator;
import java.util.Random;

public class InstructionMemoryTest {
    private static final Instruction[] INSTRUCTIONs = {
        new DataMovementInstruction(MemoryInstructionSet.INIT, -1, 1, 2),
        new DataMovementInstruction(MemoryInstructionSet.INIT, -1, 2, 5),
        new DataMovementInstruction(MemoryInstructionSet.INIT, -1, 3, 5),
        new DataMovementInstruction(MemoryInstructionSet.INIT, -1, 1, 5),
        new ArithmeticInstruction(Operator.ADD, 1, 2, 3),
    };
    private static final InstructionMemory INSTRUCTION_MEMORY = new InstructionMemory(0);

    public static void main(String[] args) {
        log("Loading instructions into memory");
        INSTRUCTION_MEMORY.loadInstructions(INSTRUCTIONs);
        log("Loading completed, retriving instructions");
        Random generator = new Random();
        for (int i = 0; i < 100; i++) {
            int val = generator.nextInt() % INSTRUCTIONs.length;
            INSTRUCTION_MEMORY.setAddress(val);
            assert INSTRUCTION_MEMORY.getInstruction() == INSTRUCTIONs[val];
        }
        log("All 100 retrival tests passed");

    }

    public static void log(String message){
        System.out.println(message);
    }
}
