package Chip;
import Components.*;
import Instructions.Instruction;
import MemoryMappedComponents.Bus;
import MemoryMappedComponents.SerialAdvancedTechnologyAttachment;
import Peripherals.Keyboard;
import Peripherals.RandomNumberGenerator;
import java.nio.file.Paths;

public class CentralProcessingUnit {
    private final ControlUnit controlUnit;
    private final ArithmeticLogicUnit arithmeticLogicUnit;
    private final RegisterFile registerFile;
    private final ProgramCounter programCounter;
    private final InstructionMemory instructionMemory;
    private final DataMemory dataMemory;
    private final CallStack callStack;
    private final Bus memoryBus;
    
    public CentralProcessingUnit(int entryPoint){
        arithmeticLogicUnit = new ArithmeticLogicUnit();
        registerFile = new RegisterFile(64);
        programCounter = new ProgramCounter(entryPoint);
        instructionMemory = new InstructionMemory(entryPoint);
        dataMemory = new DataMemory(4096);
        callStack = new CallStack(1024);

        DiskDriver disk = new DiskDriver(Paths.get("data", "disk.img"), 0x40000);

        RandomAccessMemory randomAccessMemory = new RandomAccessMemory(0xF000);
        SerialAdvancedTechnologyAttachment sata = new SerialAdvancedTechnologyAttachment(4, disk);
        RandomNumberGenerator rng = new RandomNumberGenerator();
        Keyboard keyboard = new Keyboard();

        memoryBus = new Bus();
        memoryBus.map(0, 4096, dataMemory);
        memoryBus.map(4096, 0xF000, randomAccessMemory);
        memoryBus.map(0x10000, 4, sata);
        memoryBus.map(0x10004, 2, keyboard);
        memoryBus.map(0x10006, 1, rng);

        //Keyboard logger for now
        //TODO: pair with the screen peripheral 
        javax.swing.JFrame kbdFrame = new javax.swing.JFrame("Virtual Keyboard Input");
        kbdFrame.setSize(300, 120);
        kbdFrame.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
        kbdFrame.addKeyListener(keyboard);
        kbdFrame.setFocusable(true);
        kbdFrame.setVisible(true);
        kbdFrame.requestFocusInWindow();

        controlUnit = new ControlUnit(arithmeticLogicUnit, registerFile, memoryBus, instructionMemory, programCounter, callStack);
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
