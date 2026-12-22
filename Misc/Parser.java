package Misc;

import InstructionSet.ArithmeticOperator;
import InstructionSet.ControlOperator;
import InstructionSet.MemoryOperator;
import InstructionSet.Operator;
import Instructions.Instruction;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Parser {
    public static final Map<String, Operator> stringToOperator = new HashMap<>();

    static {
        stringToOperator.put("add", ArithmeticOperator.ADD);
        stringToOperator.put("sub", ArithmeticOperator.SUB);
        stringToOperator.put("mul", ArithmeticOperator.MUL);
        stringToOperator.put("div", ArithmeticOperator.DIV);
        stringToOperator.put("mod", ArithmeticOperator.MOD);
        stringToOperator.put("and", ArithmeticOperator.AND);
        stringToOperator.put("or", ArithmeticOperator.OR);
        stringToOperator.put("nand", ArithmeticOperator.NAND);
        stringToOperator.put("nor", ArithmeticOperator.NOR);
        stringToOperator.put("xor", ArithmeticOperator.XOR);
        stringToOperator.put("rshift", ArithmeticOperator.RSHIFT);
        stringToOperator.put("lshift", ArithmeticOperator.LSHIFT);

        stringToOperator.put("load", MemoryOperator.LOAD);
        stringToOperator.put("store",MemoryOperator.STORE);
        stringToOperator.put("move", MemoryOperator.MOVE);
        stringToOperator.put("init", MemoryOperator.INIT);

        stringToOperator.put("jump", ControlOperator.JUMP);
        stringToOperator.put("jz", ControlOperator.JZ);
        stringToOperator.put("jn", ControlOperator.JN);
        stringToOperator.put("jc", ControlOperator.JC);
        stringToOperator.put("jo", ControlOperator.JO);
        stringToOperator.put("call", ControlOperator.CALL);
        stringToOperator.put("ret", ControlOperator.RET);
        stringToOperator.put("halt", ControlOperator.HALT);
    }

    public static int parseValue(String s){
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            String trimmed = s.trim();
            if (trimmed.isEmpty()) {
                throw new NumberFormatException("Empty string");
            }
        
            int sign = 1;
            int index = 0;
            if (trimmed.charAt(0) == '-') {
                sign = -1;
                index = 1;
            } else if (trimmed.charAt(0) == '+') {
                index = 1;
            }
        
            if (trimmed.startsWith("0b", index) || trimmed.startsWith("0B", index)) {
                String binaryDigits = trimmed.substring(index + 2);
                return sign * Integer.parseInt(binaryDigits, 2);
            }
        
            return Integer.decode(trimmed);
        }
    }

    public static String stripInlineComment(String line, int index, boolean[] inBlockComment) {
        if (index >= line.length()) return "";

        if (!inBlockComment[0] && line.startsWith("//", index)) return "";

        if (!inBlockComment[0] && line.startsWith("/*", index)) {
            inBlockComment[0] = true;
            return stripInlineComment(line, index + 2, inBlockComment);
        }

        if (inBlockComment[0] && line.startsWith("*/", index)) {
            inBlockComment[0] = false;
            return stripInlineComment(line, index + 2, inBlockComment);
        }

        if (inBlockComment[0]) {
            return stripInlineComment(line, index + 1, inBlockComment);
        }

        return line.charAt(index) + stripInlineComment(line, index + 1, inBlockComment);
    }

    public static void collectLabels(List<String> lines, int lineIndex, int address, Map<String, Integer> labels) {
        if (lineIndex >= lines.size()) return;

        String line = cleanLine(lines.get(lineIndex));
        if (line.isEmpty()) {
            collectLabels(lines, lineIndex + 1, address, labels);
        } else if (line.startsWith(".")) {
            String label = line.substring(1).trim().toLowerCase();
            if (label.isEmpty() || label.matches(".*\\s+.*")) {
                throw new IllegalArgumentException("Invalid label declaration: " + line);
            }
            if (labels.putIfAbsent(label, address) != null) {
                throw new IllegalArgumentException("Duplicate label: ." + label);
            }
            collectLabels(lines, lineIndex + 1, address, labels);
        } else {
            collectLabels(lines, lineIndex + 1, address + 1, labels);
        }
    }

    private static String cleanLine(String line) {
        return line.trim().replaceAll("[;\\s]+$", "").trim();
    }

    public static void parseInstructions(List<String> lines, int lineIndex, Map<String, Integer> labels, List<Instruction> instructions) {
        if (lineIndex >= lines.size()) return;

        String line = cleanLine(lines.get(lineIndex));
        if (!line.isEmpty() && !line.startsWith(".")) {
            instructions.add(Instruction.fromString(line, labels));
        }
        parseInstructions(lines, lineIndex + 1, labels, instructions);
    }
}
