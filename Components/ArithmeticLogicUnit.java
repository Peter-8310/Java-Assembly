package Components;

import InstructionSet.ArithmeticOperator;
import Misc.Flag;

public class ArithmeticLogicUnit {
    private int a;
    private int b;
    private int out;
    private boolean zeroFlag;
    private boolean carryFlag;
    private boolean negativeFlag;
    private boolean overflowFlag;
    private ArithmeticOperator operator;

    public ArithmeticLogicUnit() {
        a = 0;
        b = 0;
        out = 0;
        operator = ArithmeticOperator.ADD;
        zeroFlag = true;
        carryFlag = false;
        negativeFlag = false;
        overflowFlag = false;
    }

    private int execute() {
        if (operator == null) return 0;

        int val = switch (operator) {
            case ADD -> a + b;
            case SUB -> a - b;
            case MUL -> a * b;
            case DIV -> { 
                if (b == 0){
                    throw new ArithmeticException("Arithmetic fault: division by 0");
                }
                yield a / b;
            }
            case MOD -> {
                if (b == 0){
                    throw new ArithmeticException("Arithmetic fault: modulo division by 0");
                }
                yield a % b;
            }
            case AND -> a & b;
            case OR -> a | b;
            case NAND -> ~(a & b);
            case NOR -> ~(a | b);
            case XOR -> a ^ b;
            case RSHIFT -> a >>> b;
            case LSHIFT -> a << b;
        };

        setFlags(val);
        
        return val;
    }

    private void setFlags(int val) {
        // 0x80000000 is (1 << 31), isolating the 32-bit sign bit
        // 0xFFFFFFFF is the unsigned -1 (0b11111111111111111111111111111111) as a long to avoid integer overflow
        zeroFlag = (val == 0);
        negativeFlag = ((val & 0x80000000) != 0);

        switch (operator) {
            case ADD -> {
                overflowFlag = ((~(a ^ b) & (a ^ val) & 0x80000000) != 0);
                long unsignedSum = (a & 0xFFFFFFFFL) + (b & 0xFFFFFFFFL);
                carryFlag = (unsignedSum >>> 32) != 0;
            }
            case SUB -> {
                overflowFlag = (((a ^ b) & (a ^ val) & 0x80000000) != 0);
                carryFlag = Integer.compareUnsigned(a, b) < 0;
            }
            case MUL -> {
                long prod = (long) a * (long) b;
                overflowFlag = ((int) prod != prod);
                carryFlag = false;
            }
            case DIV -> {
                carryFlag = false;
                overflowFlag = (a == Integer.MIN_VALUE && b == -1);
            }
            default -> {
                carryFlag = false;
                overflowFlag = false;
            }
        }
    }

    public int getOutput() {
        return out;
    }

    public boolean getFlag(Flag flag) {
        return switch (flag) {
            case ZERO -> zeroFlag;
            case CARRY -> carryFlag;
            case NEGATIVE -> negativeFlag;
            case OVERFLOW -> overflowFlag;
        };
    }

    public void setA(int val) {
        a = val;
        out = execute();
    }

    public void setB(int val) {
        b = val;
        out = execute();
    }

    public void setOperator(ArithmeticOperator op) {
        this.operator = op;
        out = execute();
    }
}
