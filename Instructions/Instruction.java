package Instructions;

import Components.ArithmeticLogicUnit;
import Components.CallStack;
import Components.ProgramCounter;
import Components.RegisterFile;
import InstructionSet.ArithmeticOperator;
import InstructionSet.ControlOperator;
import InstructionSet.MemoryOperator;
import InstructionSet.Operator;
import MemoryMappedComponents.BusDevice;
import Misc.Parser;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

public abstract class Instruction{

    public abstract void execute(ArithmeticLogicUnit arithmeticLogicUnit, RegisterFile registerFile);
    public abstract void execute(RegisterFile registerFile, BusDevice memoryBus);
    public abstract void execute(ProgramCounter programCounter, CallStack callStack, ArithmeticLogicUnit ArithmeticLogicUnit);

    public static Instruction fromString(String line){
        return fromString(line, Collections.emptyMap());
    }

    public static Instruction fromString(String line, Map<String, Integer> labels){
        // wth is this line bro 😭
        line = line.replaceAll("[;\\s]+$", "").trim().toLowerCase();

        String[] tokens = line.split("\\s+");
        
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
                            registerAddrs[i] = Parser.parseValue(operand.substring(1));
                            i++;
                        }
                        return new ArithmeticInstruction(arithmeticOpCode, registerAddrs[0], registerAddrs[1], registerAddrs[2]);
                    } catch (NumberFormatException _) {
                        throw new NumberFormatException("Parser fault: register "+ operands[i] +" not formatted correctly");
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
                                registerAddrs[i] = Parser.parseValue(operand);
                            } else {
                                registerAddrs[i] = Parser.parseValue(operand.substring(1));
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
                case ControlOperator controlOpcode ->{
                    String[] operands = Arrays.copyOfRange(tokens, 1, tokens.length);
                    int instructionAddr;
                    if (controlOpcode == ControlOperator.HALT || controlOpcode == ControlOperator.RET) {
                        if (operands.length != 0) {
                            throw new IllegalArgumentException("Parser fault: " + controlOpcode + " takes no operands");
                        }
                        instructionAddr = -1;
                    } else {
                        if (operands.length != 1) {
                            throw new IllegalArgumentException("Parser fault: " + controlOpcode + " requires one target");
                        }
                        String target = operands[0];
                        try {
                            instructionAddr = Parser.parseValue(target);
                        } catch (NumberFormatException numberException) {
                            String label = target.startsWith(".") ? target.substring(1) : target;
                            Integer labelAddress = labels.get(label);
                            if (labelAddress == null) {
                                throw new IllegalArgumentException("Parser fault: label " + target + " not found", numberException);
                            }
                            instructionAddr = labelAddress;
                        }
                    }
                    return new ControlInstruction(controlOpcode, instructionAddr);
                }
                default -> {
                    throw new IllegalArgumentException("Parser fault: opCode "+ opCode + " not found");
                }
            }
        } else {
            throw new IllegalArgumentException("Parser fault: operator "+ operator + " not found");
        }
    }

    @Override
    public abstract String toString();

}