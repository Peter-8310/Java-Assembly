package Misc;

import InstructionSet.ArithmeticOperator;
import InstructionSet.ControlOperator;
import InstructionSet.MemoryOperator;
import InstructionSet.Operator;
import java.util.HashMap;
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

    public static String stripInlineComment(String line, int index, boolean inBlockComment) {
        if (index >= line.length()) return "";
        
        if (!inBlockComment && line.startsWith("//", index)) return "";
        if (!inBlockComment && line.startsWith("/*", index)) return stripInlineComment(line, index + 2, true);

        if (inBlockComment && line.startsWith("*/", index)) return stripInlineComment(line, index + 2, false);

        if (inBlockComment) {
            return stripInlineComment(line, index + 1, true);
        } else {
            return line.charAt(index) + stripInlineComment(line, index + 1, false);
        }
    }
}
