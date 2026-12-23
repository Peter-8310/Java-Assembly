package Instructions;

import Components.ArithmeticLogicUnit;
import Components.CallStack;
import Components.ProgramCounter;
import Components.RegisterFile;
import InstructionSet.ControlOperator;
import MemoryMappedComponents.BusDevice;
import Misc.Flag;

/**
 * An instruction that changes control flow by jumping, conditionally
 * branching, calling a subroutine, returning, or halting execution.
 * <p>
 * Conditional branches test the ALU status flags. Calls save a return address
 * on the call stack, while returns restore the most recently saved address.
 */
public class ControlInstruction extends Instruction{
    private final ControlOperator instruction;
    private final int addrTo;

    /**
     * Creates a control instruction.
     *
     * @param opCode the control operation to perform
     * @param instructionAddrTo the target address for jump, branch, or call
     *        operations; ignored for {@code HALT} and {@code RET}
     * @throws IllegalArgumentException if {@code opCode} is {@code null}
     */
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

    /**
     * Executes this instruction using the program counter, call stack, and ALU.
     * {@code JUMP} changes the program counter unconditionally; {@code JZ},
     * {@code JN}, {@code JC}, and {@code JO} branch when their corresponding
     * ALU flags are set. {@code CALL} pushes a return address before jumping,
     * and {@code RET} pops an address and jumps to it. {@code HALT} makes no
     * changes here; the control unit detects it through {@link #isHalt()}.
     *
     * @param programCounter the program counter whose next address may change
     * @param callStack the stack used by call and return operations
     * @param arithmeticLogicUnit the ALU supplying branch status flags
     * @throws IllegalStateException if a call overflows the stack or a return
     *         attempts to pop an empty stack
     */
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

    /**
     * Reports whether this instruction represents {@code HALT}.
     *
     * @return {@code true} if this is a halt instruction; {@code false}
     *         otherwise
     */
    public boolean isHalt() {
        return instruction == ControlOperator.HALT;
    }

    /**
     * This instruction does not execute through the ALU/register-file
     * interface.
     *
     * @param arithmeticLogicUnit the ALU supplied by the execution interface
     * @param registerFile the register file supplied by the execution interface
     * @throws UnsupportedOperationException always; control instructions
     *         require the control-flow execution interface
     */
    @Override
    public void execute(ArithmeticLogicUnit arithmeticLogicUnit, RegisterFile registerFile){
        throw new UnsupportedOperationException("ControlInstruction does not execute with an arithmetic logic unit.");
    }
    /**
     * This instruction does not execute through the memory interface.
     *
     * @param registerFile the register file supplied by the execution interface
     * @param memoryBus the memory bus supplied by the execution interface
     * @throws UnsupportedOperationException always; control instructions
     *         require the control-flow execution interface
     */
    @Override
    public void execute(RegisterFile registerFile, BusDevice memoryBus){
        throw new UnsupportedOperationException("ControlInstruction does not execute with a register file.");
    }

    /**
     * Returns a readable representation of this instruction and its target
     * address.
     *
     * @return this control instruction's operation and target address
     */
    @Override
    public String toString(){
        return "ControlInstruction(" + instruction + ", toAddress: " + addrTo + ")";
    }

}
