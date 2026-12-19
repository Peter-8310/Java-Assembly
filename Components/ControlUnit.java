package Components;
import Instructions.ArithmeticInstruction;
import Instructions.DataMovementInstruction;
import Instructions.Instruction;

public class ControlUnit {
    private final ArithmeticLogicUnit arithmeticLogicUnit;
    private final RegisterFile registerFile;
    private final DataMemory dataMemory;
    
    private ProgramCounter programCounter; 
    private InstructionMemory instructionMemory; 


    public ControlUnit(ArithmeticLogicUnit arithmeticLogicUnit, RegisterFile registerFile, DataMemory dataMemory){
        this.arithmeticLogicUnit = arithmeticLogicUnit;
        this.registerFile = registerFile;
        this.dataMemory = dataMemory;
    }

    public void fetchAndExecute(){
        int address = programCounter.fetchAndIncrement();

        instructionMemory.setAddress(address);
        Instruction instruction = instructionMemory.getInstruction();

        switch (instruction) {
            case ArithmeticInstruction arithmetic -> arithmetic.execute(arithmeticLogicUnit, registerFile);
            case DataMovementInstruction dataMovement -> dataMovement.execute(registerFile, dataMemory);
            
            default -> throw new IllegalArgumentException("Unknown instruction type");
        }

        programCounter.clock();
    }

}
