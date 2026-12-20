package Testing.ComponentsTesting;

import Components.InstructionMemory;
import InstructionSet.ArithmeticOperator;
import InstructionSet.MemoryOperator;
import Instructions.ArithmeticInstruction;
import Instructions.DataMovementInstruction;
import Instructions.Instruction;
import java.util.Random;

public class InstructionMemoryTest {
    private static final Instruction[] INSTRUCTIONs = {
        new DataMovementInstruction(MemoryOperator.INIT, -1, 1, 2),
        new DataMovementInstruction(MemoryOperator.INIT, -1, 2, 5),
        new DataMovementInstruction(MemoryOperator.INIT, -1, 3, 5),
        new DataMovementInstruction(MemoryOperator.INIT, -1, 1, 5),
        new ArithmeticInstruction(ArithmeticOperator.ADD, 1, 2, 3),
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
