package Testing.InstructionsTesting;
import java.io.File;
import java.util.Scanner;

import Instructions.Instruction;

public class InstructionParseTesting {
    public static void main(String[] args) throws java.io.FileNotFoundException {
        String path = "src/simple.jasm";

        File file = new File(path);
        Scanner scanner = new Scanner(file);

        while (scanner.hasNext()){
            String line = scanner.nextLine();

            Instruction instruction = Instruction.fromString(line);
            log(instruction);
        }

    }
    public static void log(Object message){
        System.out.println(message.toString());
    }
}
