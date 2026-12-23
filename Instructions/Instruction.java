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

/**
 * Base type for executable instructions supported by the processor.
 * <p>
 * Each instruction implements the execution overload appropriate to its
 * instruction category. An instruction may reject overloads that do not apply
 * to it.
 */
public abstract class Instruction{

    /**
     * Creates an instruction base instance for a concrete instruction
     * implementation.
     */
    public Instruction() {}

    /**
     * Executes this instruction using the ALU and register-file interface.
     *
     * @param arithmeticLogicUnit the ALU available to the instruction
     * @param registerFile the register file available to the instruction
     */
    public abstract void execute(ArithmeticLogicUnit arithmeticLogicUnit, RegisterFile registerFile);

    /**
     * Executes this instruction using the register-file and memory-bus
     * interface.
     *
     * @param registerFile the register file available to the instruction
     * @param memoryBus the memory bus available to the instruction
     */
    public abstract void execute(RegisterFile registerFile, BusDevice memoryBus);

    /**
     * Executes this instruction using the control-flow interface.
     *
     * @param programCounter the program counter available to the instruction
     * @param callStack the call stack available to the instruction
     * @param ArithmeticLogicUnit the ALU available to the instruction
     */
    public abstract void execute(ProgramCounter programCounter, CallStack callStack, ArithmeticLogicUnit ArithmeticLogicUnit);

    /**
     * Parses an assembly instruction without resolving symbolic labels.
     *
     * @param line the assembly instruction text
     * @return the instruction represented by {@code line}
     * @throws IllegalArgumentException if the operator or operands are invalid
     */
    public static Instruction fromString(String line){
        return fromString(line, Collections.emptyMap());
    }

    /**
     * Parses an assembly instruction, resolving symbolic control-flow labels
     * with the supplied map.
     *
     * @param line the assembly instruction text
     * @param labels a mapping from label names to instruction addresses
     * @return the instruction represented by {@code line}
     * @throws IllegalArgumentException if the operator, operands, or referenced
     *         label are invalid
     */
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

    /**
     * Returns a readable representation of this instruction.
     *
     * @return a string representation of this instruction
     */
    @Override
    public abstract String toString();

}