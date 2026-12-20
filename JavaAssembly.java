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
        String path = "src/simple.jasm";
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
        for (Instruction instruction : instructions) {
            log(instruction);
        }
    }

    public static void log(Object message){
        System.out.println(message.toString());
    }
}
