package Instructions;

import Components.ArithmeticLogicUnit;
import Components.DataMemory;
import Components.RegisterFile;
import InstructionSet.ArithmeticOperator;
import InstructionSet.MemoryOperator;
import InstructionSet.Operator;
import Misc.Parser;
import java.util.Arrays;

public abstract class Instruction{
    public abstract void execute(ArithmeticLogicUnit arithmeticLogicUnit, RegisterFile registerFile);
    public abstract void execute(RegisterFile registerFile, DataMemory dataMemory);

    //INIT r1 2;
    public static Instruction fromString(String line){
        line = Parser.stripInlineComment(line, 0, false).trim().replaceAll("[;\\s]+$", "").toLowerCase(); // wth is this line bro 😭

        String[] tokens = line.split(" ");
        
        String operator = tokens[0];
        if (Parser.stringToOperator.containsKey(operator)){
            Operator opCode = Parser.stringToOperator.get(operator);
            switch (opCode) {
                case ArithmeticOperator arithmeticOpCode -> {
                    String[] operands = Arrays.copyOfRange(tokens, 1, tokens.length);
                    if (operands.length > 3) throw new IllegalArgumentException("Parser fault: arithmetic operands more than 2");
                    int i = 0;
                    try {
                        int[] registerAddrs = new int[3];
                        for (String operand:operands) {
                            registerAddrs[i] = Integer.parseInt(operand.substring(1));
                            i++;
                        }
                        //For some reasons arithmetiO
                        return new ArithmeticInstruction(arithmeticOpCode, registerAddrs[0], registerAddrs[1], registerAddrs[2]);
                    } catch (NumberFormatException _) {
                        throw new NumberFormatException("Parser fault: register"+ operands[i] +" not formatted correctly");
                    }
                }
                case MemoryOperator memoryOpCode -> {
                    String[] operands = Arrays.copyOfRange(tokens, 1, tokens.length);
                    if (operands.length > 2) throw new IllegalArgumentException("Parser fault: memory operands more than 2");
                    int i = 0;
                    try {
                        int[] registerAddrs = new int[2];
                        for (String operand:operands) {
                            if (memoryOpCode.equals(MemoryOperator.INIT) && i == 1){
                                registerAddrs[i] = Integer.parseInt(operand);
                            } else {
                                registerAddrs[i] = Integer.parseInt(operand.substring(1));
                            }
                            
                            i++;
                        }
                        switch (memoryOpCode){
                            case INIT ->{
                                return new DataMovementInstruction(memoryOpCode, -1, registerAddrs[0], registerAddrs[1]);
                            }
                            default ->{
                                return new DataMovementInstruction(memoryOpCode, registerAddrs[0], registerAddrs[1], -1);
                            }
                        }
                    } catch (NumberFormatException e) {
                        throw new NumberFormatException("Parser fault: " + operands[i] + " not formatted correctly: " + e.getMessage());
                    }
                }
                default -> {
                    throw new IllegalArgumentException("Parser fault: opCode"+ opCode + " not found");
                }
            }
        } else {
            throw new IllegalArgumentException("Parser fault: operator"+ operator + " not found");
        }
    }

    @Override
    public abstract String toString();

}