package Components;
import Instructions.ArithmeticInstruction;
import Instructions.ControlInstruction;
import Instructions.DataMovementInstruction;
import Instructions.Instruction;
import MemoryMappedComponents.BusDevice;

/**
 * Coordinates instruction fetch and execution for the CPU components.
 * <p>
 * Each call to {@link #fetchAndExecute()} fetches one instruction, dispatches
 * it to the appropriate component, and advances the program counter unless
 * the instruction halts execution.
 */
public class ControlUnit {
    private final ArithmeticLogicUnit arithmeticLogicUnit;
    private final RegisterFile registerFile;
    private final InstructionMemory instructionMemory;
    private final ProgramCounter programCounter;  
    private final CallStack callStack;
    private final BusDevice memoryBus;  
    private boolean halted;
    private Instruction currentInstruction;
    


    /**
     * Creates a control unit using the supplied CPU components.
     *
     * @param arithmeticLogicUnit the ALU used for arithmetic and control tests
     * @param registerFile the general-purpose register file
     * @param dataMemory the memory used by data movement instructions
     * @param instructionMemory the memory that supplies instructions
     * @param programCounter the source and destination of instruction addresses
     * @param callStack the stack used by control instructions
     */
    public ControlUnit(ArithmeticLogicUnit arithmeticLogicUnit, RegisterFile registerFile, BusDevice memoryBus, InstructionMemory instructionMemory, ProgramCounter programCounter, CallStack callStack){
        this.arithmeticLogicUnit = arithmeticLogicUnit;
        this.registerFile = registerFile;
        this.instructionMemory = instructionMemory;
        this.programCounter = programCounter;
        this.callStack = callStack;
        this.memoryBus = memoryBus;
    }

    /**
     * Reports whether execution has reached a halt instruction.
     *
     * @return {@code true} after a halt instruction executes; {@code false}
     *         otherwise
     */
    public boolean isHalted() {
        return halted;
    }

    public Instruction getCurrentInstruction() {
        return currentInstruction;
    }

    /**
     * Fetches and executes the instruction at the program counter.
     * <p>
     * A call after the control unit has halted performs no operation. For a
     * normal instruction, the program counter advances after execution.
     *
     * @throws IllegalArgumentException if the fetched instruction type is
     *         unsupported
     */
    public void fetchAndExecute(){
        if (halted) return;

        int address = programCounter.fetchAndIncrement();

        instructionMemory.setAddress(address);
        Instruction instruction = instructionMemory.getInstruction();
        currentInstruction = instruction;

        switch (instruction) {
            case ArithmeticInstruction arithmetic -> arithmetic.execute(arithmeticLogicUnit, registerFile);
            case DataMovementInstruction dataMovement -> dataMovement.execute(registerFile, memoryBus);
            case ControlInstruction control -> control.execute(programCounter, callStack, arithmeticLogicUnit);
            default -> throw new IllegalArgumentException("Unknown instruction type");
        }

        if (instruction instanceof ControlInstruction control && control.isHalt()) {
            halted = true;
            return;
        }

        programCounter.clock();
    }

}
