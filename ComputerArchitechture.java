
import Chip.CentralProcessingUnit;
import Chip.DiskDriver;
import Chip.RandomAccessMemory;
import Instructions.Instruction;
import MemoryMappedComponents.Bus;
import MemoryMappedComponents.SerialAdvancedTechnologyAttachment;
import Peripherals.Keyboard;
import Peripherals.RandomNumberGenerator;
import java.nio.file.Paths;


public class ComputerArchitechture {
    private final CentralProcessingUnit centralProcessingUnit;
    private final RandomAccessMemory randomAccessMemory ;
    private final SerialAdvancedTechnologyAttachment sata;
    private final RandomNumberGenerator rng;
    private final Keyboard keyboard;
    private final DiskDriver disk;

    public ComputerArchitechture(int entryPoint){
        centralProcessingUnit = new CentralProcessingUnit(entryPoint);
        randomAccessMemory = new RandomAccessMemory(0xF000);
        disk = new DiskDriver(Paths.get("data", "disk.img"), 0x40000);
        sata = new SerialAdvancedTechnologyAttachment(4, disk);
        rng = new RandomNumberGenerator();
        keyboard = new Keyboard();

        Bus memoryBus = centralProcessingUnit.getMemoryBus();
        memoryBus.map(4096, 0xF000, randomAccessMemory);
        memoryBus.map(0x10000, 4, sata);
        memoryBus.map(0x10004, 2, keyboard);
        memoryBus.map(0x10006, 1, rng);

    }

    public void loadInstructionsIntoMemory(Instruction[] instructions){
        centralProcessingUnit.loadInstructionsIntoMemory(instructions);
    }

    public void run(){
        centralProcessingUnit.run();
    }

    public void visualDebug(){
        centralProcessingUnit.visualDebug();
    }

    public void step(){
        centralProcessingUnit.step();


    }
    public void debugRegisters(int... addresses){
        centralProcessingUnit.debugRegisters(addresses);
    }
}
