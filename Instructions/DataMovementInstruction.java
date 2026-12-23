package Instructions;

import Components.ArithmeticLogicUnit;
import Components.CallStack;
import Components.ProgramCounter;
import Components.RegisterFile;
import InstructionSet.MemoryOperator;
import MemoryMappedComponents.BusDevice;

/**
 * An instruction that transfers data between registers and a memory bus, or
 * initializes a register with an immediate value.
 * <p>
 * The operation determines the meaning of the stored register addresses:
 * {@code LOAD} reads a memory address from a register and writes the fetched
 * value to a register; {@code STORE} reads the value and memory address from
 * registers; {@code MOVE} copies one register to another; and {@code INIT}
 * writes an immediate value to a register.
 */
public class DataMovementInstruction extends Instruction{

    private final MemoryOperator opCode;
    private final int registerFromAddress;
    private final int registerInputValue;
    private final int registerToAddress;

    /**
     * Creates a data-movement instruction.
     *
     * @param opCode the operation to perform
     * @param registerFromAddress source register address, or the register
     *        containing the memory address for {@code LOAD}; unused by
     *        {@code INIT}
     * @param registerToAddress destination register address, or for
     *        {@code STORE}, the register containing the memory address
     * @param registerInputValue immediate value used by {@code INIT}; unused
     *        by other operations
     * @throws IllegalArgumentException if {@code opCode} is {@code null}
     */
    public DataMovementInstruction(MemoryOperator opCode, int registerFromAddress, int registerToAddress, int registerInputValue){
        if (opCode == null) {
            throw new IllegalArgumentException("Instruction opcode cannot be null.");
        }
        this.opCode = opCode;
        this.registerToAddress = registerToAddress;
        this.registerFromAddress = registerFromAddress;
        this.registerInputValue = registerInputValue;
    }

    /**
     * Executes this instruction using the register file and memory bus.
     * <ul>
     *   <li>{@code LOAD} reads a memory address from {@code registerFromAddress},
     *       then stores the fetched memory value in {@code registerToAddress}.</li>
     *   <li>{@code STORE} reads the value from {@code registerFromAddress} and
     *       the memory address from {@code registerToAddress}, then writes the
     *       value to memory.</li>
     *   <li>{@code MOVE} copies the value in {@code registerFromAddress} to
     *       {@code registerToAddress}.</li>
     *   <li>{@code INIT} writes the immediate value to
     *       {@code registerToAddress}.</li>
     * </ul>
     *
     * @param registerFile the register file containing sources and destinations
     * @param memoryBus the memory device used by {@code LOAD} and {@code STORE}
     * @throws IllegalArgumentException if a register address is invalid, or if
     *         the memory device rejects a memory address
     */
    @Override
    public void execute(RegisterFile registerFile, BusDevice memoryBus) {
        switch (opCode){
            case LOAD -> {
                registerFile.setReadAddress1(registerFromAddress);
                int memoryAddress = registerFile.getReadData1();

                memoryBus.setReadAddress(memoryAddress);
                int valueFrom = memoryBus.getReadData();
                
                registerFile.setWriteAddress(registerToAddress);
                registerFile.setDataIn(valueFrom);
                registerFile.setWriteEnable(true);
                registerFile.clock();
                registerFile.setWriteEnable(false);
            }

            case STORE -> {
                registerFile.setReadAddress1(registerFromAddress);
                registerFile.setReadAddress2(registerToAddress);

                int storeValue = registerFile.getReadData1();
                int memoryAddress = registerFile.getReadData2();

                memoryBus.setWriteAddress(memoryAddress);
                memoryBus.setDataIn(storeValue);
                memoryBus.setWriteEnable(true);
                memoryBus.clock();
                memoryBus.setWriteEnable(false);

            }

            case MOVE -> {
                registerFile.setReadAddress1(registerFromAddress);
                int value = registerFile.getReadData1();

                registerFile.setWriteAddress(registerToAddress);
                registerFile.setDataIn(value);
                registerFile.setWriteEnable(true);
                registerFile.clock();
                registerFile.setWriteEnable(false);
            }

            case INIT -> {
                registerFile.setWriteAddress(registerToAddress);
                registerFile.setDataIn(registerInputValue);
                registerFile.setWriteEnable(true);
                registerFile.clock();
                registerFile.setWriteEnable(false);
            }
        }
    }

    /**
     * This instruction does not execute through the ALU/register-file
     * interface.
     *
     * @param arithmeticLogicUnit the ALU supplied by the execution interface
     * @param registerFile the register file supplied by the execution interface
     * @throws UnsupportedOperationException always; data-movement instructions
     *         require the memory execution interface
     */
    @Override
    public void execute(ArithmeticLogicUnit arithmeticLogicUnit, RegisterFile registerFile) {
        throw new UnsupportedOperationException("DataMovementInstruction does not execute with an arithmetic logic unit.");
    }

    /**
     * This instruction does not execute through the control-flow interface.
     *
     * @param programCounter the program counter supplied by the execution
     *                       interface
     * @param callStack the call stack supplied by the execution interface
     * @param ArithmeticLogicUnit the ALU supplied by the execution interface
     * @throws UnsupportedOperationException always; data-movement instructions
     *         require the memory execution interface
     */
    @Override
    public void execute(ProgramCounter programCounter, CallStack callStack, ArithmeticLogicUnit ArithmeticLogicUnit) {
        throw new UnsupportedOperationException("DataMovementInstruction does not execute with a program counter.");
    }

    /**
     * Returns a readable representation of this instruction and its operands.
     *
     * @return this instruction's operation and operand addresses or immediate
     */
    @Override
    public String toString(){
        if (opCode == MemoryOperator.INIT) {
            return "DataMovementInstruction(" + opCode + ", addressTo:" + registerToAddress + ", immediate:" + registerInputValue + ")";
        }
        return "DataMovementInstruction(" + opCode + ", addressFrom:" + registerFromAddress + ", addressTo" + registerToAddress + ")";
    }
}
