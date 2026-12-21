package Instructions;

import Components.ArithmeticLogicUnit;
import Components.CallStack;
import Components.ProgramCounter;
import Components.RegisterFile;
import InstructionSet.ControlOperator;
import MemoryMappedComponents.BusDevice;
import Misc.Flag;

public class ControlInstruction extends Instruction{
    private final ControlOperator instruction;
    private final int addrTo;

    public ControlInstruction(ControlOperator opCode, int instructionAddrTo) {
        if (opCode == null) {
            throw new IllegalArgumentException("Instruction cannot be null.");
        }
        this.instruction = opCode;

        switch (opCode){
            case ControlOperator.HALT -> {
                addrTo = -1;
            }
            case ControlOperator.CALL -> {
                addrTo = instructionAddrTo;
            }
            case ControlOperator.RET -> {
                addrTo = -1;
            }
            default -> {
                addrTo = instructionAddrTo;
            }
        }

    }

    @Override
    public void execute(ProgramCounter programCounter, CallStack callStack, ArithmeticLogicUnit arithmeticLogicUnit) {
        switch (instruction){
            case HALT -> {
            }
            case JUMP ->{
                programCounter.setAddress(addrTo); 
            }
            case JZ ->{
                if (arithmeticLogicUnit.getFlag(Flag.ZERO)){
                    programCounter.setAddress(addrTo);
                }
            }
            case JN ->{
                if (arithmeticLogicUnit.getFlag(Flag.NEGATIVE)){
                    programCounter.setAddress(addrTo);
                }
            }
            case JC ->{
                if (arithmeticLogicUnit.getFlag(Flag.CARRY)){
                    programCounter.setAddress(addrTo);         
                }
            }
            case JO ->{
                if (arithmeticLogicUnit.getFlag(Flag.OVERFLOW)){
                    programCounter.setAddress(addrTo);
                }
            }
            case CALL -> {
                callStack.setAddrIn(programCounter.getAddress() + 1);
                callStack.setPushPop(true);
                callStack.setEnable(true);
                callStack.clock();
                callStack.setEnable(false);
                programCounter.setAddress(addrTo);
            }
            case RET -> {
                callStack.setPushPop(false);
                callStack.setEnable(true);
                callStack.clock();
                int toAddress = callStack.getAddrOut();
                callStack.setEnable(false);
        
                programCounter.setAddress(toAddress);
            }

        }
    }

    public boolean isHalt() {
        return instruction == ControlOperator.HALT;
    }

    @Override
    public void execute(ArithmeticLogicUnit arithmeticLogicUnit, RegisterFile registerFile){
        throw new UnsupportedOperationException("ControlInstruction does not execute with an arithmetic logic unit.");
    }
    @Override
    public void execute(RegisterFile registerFile, BusDevice memoryBus){
        throw new UnsupportedOperationException("ControlInstruction does not execute with a register file.");
    }

    @Override
    public String toString(){
        return "ControlInstruction(" + instruction + ", toAddress: " + addrTo + ")";
    }

}
