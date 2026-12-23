package Instructions;

import Components.ArithmeticLogicUnit;
import Components.CallStack;
import Components.ProgramCounter;
import Components.RegisterFile;
import InstructionSet.ArithmeticOperator;
import MemoryMappedComponents.BusDevice;

/**
 * An instruction that applies an arithmetic or bitwise operation to two
 * registers and stores the result in a destination register.
 * <p>
 * Execution reads both source registers, configures the arithmetic logic unit,
 * then writes its output to the destination register.
 */
public class ArithmeticInstruction extends Instruction {
    private final ArithmeticOperator operator;

    private final int addressA;
    private final int addressB;

    private final int outputAddress;

    /**
     * Creates an arithmetic instruction with the given operation and register
     * addresses.
     *
     * @param operator the arithmetic or bitwise operation to perform
     * @param registerAddressA the address of the first source register
     * @param registerAddressB the address of the second source register
     * @param outputAddress the address of the destination register
     */
    public ArithmeticInstruction(ArithmeticOperator operator, int registerAddressA, int registerAddressB, int outputAddress) {
        this.operator = operator;
        addressA = registerAddressA;
        addressB = registerAddressB;
        this.outputAddress = outputAddress; 
    }

    /**
     * Executes this instruction using the supplied ALU and register file.
     * Both source values are read before the result is written to the
     * destination register.
     *
     * @param arithmeticLogicUnit the ALU used to compute the result
     * @param registerFile the register file containing the operands and
     *                     destination
     * @throws IllegalArgumentException if any register address is invalid
     * @throws ArithmeticException if the operation divides or takes a
     *         remainder by zero
     */
    @Override
    public void execute(ArithmeticLogicUnit arithmeticLogicUnit, RegisterFile registerFile){
        registerFile.setReadAddress1(addressA);
        registerFile.setReadAddress2(addressB);

        arithmeticLogicUnit.setOperator(operator);
        arithmeticLogicUnit.setA(registerFile.getReadData1());
        arithmeticLogicUnit.setB(registerFile.getReadData2());

        registerFile.setWriteEnable(true);
        registerFile.setWriteAddress(outputAddress);
        registerFile.setDataIn(arithmeticLogicUnit.getOutput());
        registerFile.clock();
        registerFile.setWriteEnable(false);
    }

    /**
     * This instruction does not execute through the data-memory interface.
     *
     * @param registerFile the register file supplied by the execution
     *                     interface
     * @param memoryBus the memory bus supplied by the execution interface
     * @throws UnsupportedOperationException always, because arithmetic
     *         instructions require an ALU
     */
    @Override
    public void execute(RegisterFile registerFile, BusDevice memoryBus) {
        throw new UnsupportedOperationException("ArithmeticInstruction does not execute with data memory.");
    }

    /**
     * This instruction does not execute through the control-flow interface.
     *
     * @param programCounter the program counter supplied by the execution
     *                       interface
     * @param callStack the call stack supplied by the execution interface
     * @param ArithmeticLogicUnit the ALU supplied by the execution interface
     * @throws UnsupportedOperationException always, because this execution
     *         path is not supported for arithmetic instructions
     */
    @Override
    public void execute(ProgramCounter programCounter, CallStack callStack, ArithmeticLogicUnit ArithmeticLogicUnit){
        throw new UnsupportedOperationException("ArithmeticInstruction does not execute with a program counter");
    }

    /**
     * Returns a readable representation of this instruction, including its
     * operation and source and destination register addresses.
     *
     * @return this instruction's operation and register addresses
     */
    @Override
    public String toString() {
        return "ArithmeticInstruction("+ operator.toString() +", addrA:" + addressA + ", addrB:"+ addressB + ", addrOut:"+ outputAddress + ")";
    }

}
