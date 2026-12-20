package Components;
import Instructions.ArithmeticInstruction;
import Instructions.ControlInstruction;
import Instructions.DataMovementInstruction;
import Instructions.Instruction;

public class ControlUnit {
    private final ArithmeticLogicUnit arithmeticLogicUnit;
    private final RegisterFile registerFile;
    private final DataMemory dataMemory;
    private final InstructionMemory instructionMemory;
    private final ProgramCounter programCounter;  
    private final CallStack callStack;


    public ControlUnit(ArithmeticLogicUnit arithmeticLogicUnit, RegisterFile registerFile, DataMemory dataMemory, InstructionMemory instructionMemory, ProgramCounter programCounter, CallStack callStack){
        this.arithmeticLogicUnit = arithmeticLogicUnit;
        this.registerFile = registerFile;
        this.dataMemory = dataMemory;
        this.instructionMemory = instructionMemory;
        this.programCounter = programCounter;
        this.callStack = callStack;
    }

    public void loadInstructionsIntoMemory(Instruction[] instructions){
        instructionMemory.loadInstructions(instructions);
    }

    public void fetchAndExecute(){
        int address = programCounter.fetchAndIncrement();

        instructionMemory.setAddress(address);
        Instruction instruction = instructionMemory.getInstruction();

        switch (instruction) {
            case ArithmeticInstruction arithmetic -> arithmetic.execute(arithmeticLogicUnit, registerFile);
            case DataMovementInstruction dataMovement -> dataMovement.execute(registerFile, dataMemory);
            case ControlInstruction control -> control.execute(programCounter, callStack);
            default -> throw new IllegalArgumentException("Unknown instruction type");
        }

        programCounter.clock();
    }

}
