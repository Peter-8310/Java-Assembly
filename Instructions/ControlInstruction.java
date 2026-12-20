package Instructions;

import Components.ArithmeticLogicUnit;
import Components.CallStack;
import Components.DataMemory;
import Components.ProgramCounter;
import Components.RegisterFile;
import InstructionSet.ControlOperator;

public class ControlInstruction extends Instruction{
    private final ControlOperator instruction;
    private final int AddrTo;
    private final boolean isCall;

    public ControlInstruction(ControlOperator opCode, int instructionAddrTo) {
        if (opCode == null) {
            throw new IllegalArgumentException("Instruction cannot be null.");
        }
        this.instruction = opCode;

        switch (opCode){
            case ControlOperator.HALT -> {
                AddrTo = -1;
                isCall = false;
            }
            case ControlOperator.CALL -> {
                AddrTo = instructionAddrTo;
                isCall = true;
            }
            case ControlOperator.RET -> {
                AddrTo = -1;
                isCall = false;
            }
            default -> {
                AddrTo = instructionAddrTo;
                isCall = false;
            }
        }

    }

    @Override
    public void execute(ProgramCounter programCounter, CallStack callStack) {
    }

    @Override
    public void execute(ArithmeticLogicUnit arithmeticLogicUnit, RegisterFile registerFile){
        throw new UnsupportedOperationException("ArithmeticInstruction does not execute with data memory.");
    }
    @Override
    public void execute(RegisterFile registerFile, DataMemory dataMemory){
        throw new UnsupportedOperationException("DataMovementInstruction does not execute with a program counter.");
    }

    @Override
    public String toString(){
        return "ControlInstruction(" + instruction + ", toAddress: " + AddrTo + ")";
    }

}
