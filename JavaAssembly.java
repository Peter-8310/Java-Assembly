import Instructions.Instruction;
import Misc.Parser;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class JavaAssembly {
    public static void main(String[] args) throws java.io.FileNotFoundException {
        String path = args[0];
        File file = new File(path);

        List<String> lines = new ArrayList<>();
        try (Scanner scanner = new Scanner(file)) {
            boolean[] inBlockComment = {false};
            while (scanner.hasNextLine()) {
                lines.add(Parser.stripInlineComment(scanner.nextLine(), 0, inBlockComment));
            }
        }

        Map<String, Integer> labels = new HashMap<>();
        Parser.collectLabels(lines, 0, 0, labels);

        List<Instruction> instructions = new ArrayList<>();
        Parser.parseInstructions(lines, 0, labels, instructions);
        log("Parsed instructions: ");
        for (Instruction instruction : instructions) {
            log(instruction);
        }
        log("");

        if (!labels.containsKey("start")){
            throw new IllegalArgumentException("Entry point .start not found");
        }
    
        int entryPoint = labels.get("start");
        CentralProcessingUnit cpu = new CentralProcessingUnit(entryPoint);
        Instruction[] arrayInstructions = instructions.toArray(Instruction[]::new);
        cpu.loadInstructionsIntoMemory(arrayInstructions);
        log("Running instructions");
        cpu.run();
        log("File "+ path + " ran successful! logging registers");
        cpu.debugRegisters(1, 2, 3, 4);
        
    }

    public static void log(Object message){
        System.out.println(message.toString());
    }
}
