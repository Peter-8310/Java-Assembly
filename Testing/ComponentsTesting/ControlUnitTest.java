package Testing.ComponentsTesting;

import Components.ArithmeticLogicUnit;
import Components.CallStack;
import Components.ControlUnit;
import Components.DataMemory;
import Components.InstructionMemory;
import Components.ProgramCounter;
import Components.RegisterFile;
import InstructionSet.ControlOperator;
import Instructions.ControlInstruction;
import Instructions.Instruction;

public class ControlUnitTest {
    public static void main(String[] args) {
        ProgramCounter programCounter = new ProgramCounter(0);
        InstructionMemory instructionMemory = new InstructionMemory(0);
        instructionMemory.loadInstructions(new Instruction[] {
            new ControlInstruction(ControlOperator.HALT, -1)
        });

        ControlUnit controlUnit = new ControlUnit(
                new ArithmeticLogicUnit(),
                new RegisterFile(4),
                new DataMemory(4),
                instructionMemory,
                programCounter,
                new CallStack(32));

        controlUnit.fetchAndExecute();
        if (!controlUnit.isHalted()) {
            throw new AssertionError("HALT should stop the control unit");
        }
        if (programCounter.getAddress() != 0) {
            throw new AssertionError("HALT should leave the program counter on the HALT instruction");
        }

        controlUnit.fetchAndExecute();
        if (programCounter.getAddress() != 0) {
            throw new AssertionError("A halted control unit should not fetch another instruction");
        }
    }
}
