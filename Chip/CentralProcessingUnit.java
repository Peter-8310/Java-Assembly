package Chip;
import Components.*;
import Instructions.Instruction;

public class CentralProcessingUnit {
    private final ControlUnit controlUnit;
    private final ArithmeticLogicUnit arithmeticLogicUnit;
    private final RegisterFile registerFile;
    private final ProgramCounter programCounter;
    private final InstructionMemory instructionMemory;
    private final DataMemory dataMemory;
    private final CallStack callStack;  
    
    public CentralProcessingUnit(int entryPoint){
        arithmeticLogicUnit = new ArithmeticLogicUnit();
        registerFile = new RegisterFile(32);
        programCounter = new ProgramCounter(entryPoint);
        instructionMemory = new InstructionMemory(entryPoint);
        dataMemory = new DataMemory(1024);
        callStack = new CallStack(128);
        controlUnit = new ControlUnit(arithmeticLogicUnit, registerFile, dataMemory, instructionMemory, programCounter, callStack);
    }

    public void loadInstructionsIntoMemory(Instruction[] instructions){
        instructionMemory.loadInstructions(instructions);
    }

    public void run(){
        while (!controlUnit.isHalted()){
            controlUnit.fetchAndExecute();
        }
    }

    public void visualDebug(){
        arithmeticLogicUnit.GraphicalUserInterface(this::step);
    }

    public void step(){
        controlUnit.fetchAndExecute();
        arithmeticLogicUnit.refreshGui();
        arithmeticLogicUnit.setInstruction(controlUnit.getCurrentInstruction());
    }

    //for testing and debug
    public void debugRegisters(int... addresses) {
        if (addresses.length % 2 != 0) {
            throw new IllegalArgumentException("Provide register addresses in pairs.");
        }

        for (int i = 0; i < addresses.length; i += 2) {
            int address1 = addresses[i];
            int address2 = addresses[i + 1];

            registerFile.setReadAddress1(address1);
            registerFile.setReadAddress2(address2);

            System.out.printf(
                "r%d = %d, r%d = %d%n",
                address1, registerFile.getReadData1(),
                address2, registerFile.getReadData2()
            );
        }
    }
}
