package Instructions;

import Components.ArithmeticLogicUnit;
import Components.DataMemory;
import Components.RegisterFile;
import ControlFlow.ControlInstructionSet;

public class ControlInstruction extends Instruction{
    private final ControlInstructionSet instruction;

    public ControlInstruction() {
        this(ControlInstructionSet.HALT);
    }

    public ControlInstruction(ControlInstructionSet instruction) {
        if (instruction == null) {
            throw new IllegalArgumentException("Instruction cannot be null.");
        }
        this.instruction = instruction;
    }

    @Override
    public void execute(ArithmeticLogicUnit arithmeticLogicUnit, RegisterFile registerFile){

    }
    @Override
    public void execute(RegisterFile registerFile, DataMemory dataMemory){

    }
    @Override
    public String toString(){
        return "ControlInstruction(" + instruction + ")";
    }

}
