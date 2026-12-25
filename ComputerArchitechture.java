import Chip.CentralProcessingUnit;
import Chip.DiskDriver;
import Chip.DisplayDriver;
import Chip.RandomAccessMemory;
import Instructions.Instruction;
import MemoryMappedComponents.Bus;
import MemoryMappedComponents.SerialAdvancedTechnologyAttachment;
import Peripherals.Keyboard;
import Peripherals.RandomNumberGenerator;
import Peripherals.Screen;
import java.nio.file.Paths;
import javax.swing.*;

public class ComputerArchitechture {
    private final CentralProcessingUnit centralProcessingUnit;
    private final RandomAccessMemory randomAccessMemory;
    private final SerialAdvancedTechnologyAttachment sata;
    private final RandomNumberGenerator rng;
    private final Keyboard keyboard;
    private final DiskDriver disk;
    private final DisplayDriver displayDriver;
    private final Screen screen;

    public ComputerArchitechture(int entryPoint) {
        centralProcessingUnit = new CentralProcessingUnit(entryPoint);
        randomAccessMemory = new RandomAccessMemory(0xF000);
        disk = new DiskDriver(Paths.get("data", "disk.img"), 0x40000);
        sata = new SerialAdvancedTechnologyAttachment(4, disk);
        rng = new RandomNumberGenerator();
        keyboard = new Keyboard();
        displayDriver = new DisplayDriver();
        screen = new Screen(displayDriver, 1);

        Bus memoryBus = centralProcessingUnit.getMemoryBus();
        memoryBus.map(4096, 0xF000, randomAccessMemory);
        memoryBus.map(0x10000, 4, sata);
        memoryBus.map(0x10004, 2, keyboard);
        memoryBus.map(0x10006, 1, rng);
        memoryBus.map(0x10007, 11, displayDriver);

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Virtual Computer");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.addKeyListener(keyboard);
            frame.setResizable(false);
            frame.add(screen);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(false);
        });
    }

    public Screen getScreen() {
        return screen;
    }

    public void loadInstructionsIntoMemory(Instruction[] instructions) {
        centralProcessingUnit.loadInstructionsIntoMemory(instructions);
    }

    public void run() {
        centralProcessingUnit.run();
    }

    public void visualDebug() {
        centralProcessingUnit.visualDebug();
    }

    public void step() {
        centralProcessingUnit.step();
    }

    public void debugRegisters(int... addresses) {
        centralProcessingUnit.debugRegisters(addresses);
    }
}
