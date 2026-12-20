package Testing.InstructionsTesting;
import Instructions.Instruction;
import Misc.Parser;
import java.io.File;
import java.util.Scanner;

public class InstructionParseTesting {
    public static void main(String[] args) throws java.io.FileNotFoundException {
        String path = "src/simple.jasm";

        File file = new File(path);

        try (Scanner scanner = new Scanner(file)) {
            boolean[] inBlockComment = {false};

            while (scanner.hasNextLine()) {
                String line = Parser.stripInlineComment(scanner.nextLine(), 0, inBlockComment).trim();

                if (line.isEmpty()) continue;

                Instruction instruction = Instruction.fromString(line);
                log(instruction);
            }
        }
    }
    public static void log(Object message){
        System.out.println(message.toString());
    }
}
