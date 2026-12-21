package Components;

import InstructionSet.ArithmeticOperator;
import Misc.Flag;

/**
 * Performs arithmetic and bitwise operations on two 32-bit integer (Java intergers) operands.
 * <p>
 * The Arithmetic logic unit (ALU) is a combinational component: changing either operand or the operator immediately recomputes the output and updates the status flags.
 */
public class ArithmeticLogicUnit {
    private int a;
    private int b;
    private int out;
    private boolean zeroFlag;
    private boolean carryFlag;
    private boolean negativeFlag;
    private boolean overflowFlag;
    private ArithmeticOperator operator;

    /**
     * Creates an ALU initialized to add zero plus zero.
     * The initial output is zero and the zero flag is set.
     */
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

    /**
     * Computes the output from the current operands and operator.
     *
     * @return the computed 32-bit result
     * @throws ArithmeticException if the operator is {@code DIV} or {@code MOD}
     *         and operand B is zero
     */
    private int compute() {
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

    /**
     * Updates the ZERO, NEGATIVE, CARRY, and OVERFLOW flags for a computed
     * result.
     *
     * @param val the computed 32-bit result
     */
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

    /**
     * Returns the result of the most recent computation.
     *
     * @return the current 32-bit ALU output
     */
    public int getOutput() {
        return out;
    }

    /**
     * Returns the state of a status flag produced by the most recent
     * computation.
     *
     * @param flag the status flag to return
     * @return {@code true} if the requested flag is set; {@code false}
     *         otherwise
     * @throws NullPointerException if {@code flag} is {@code null}
     */
    public boolean getFlag(Flag flag) {
        return switch (flag) {
            case ZERO -> zeroFlag;
            case CARRY -> carryFlag;
            case NEGATIVE -> negativeFlag;
            case OVERFLOW -> overflowFlag;
        };
    }

    /**
     * Sets operand A and immediately recomputes the ALU output and flags.
     *
     * @param val the new value for operand A
     * @throws ArithmeticException if the current operator is {@code DIV} or
     *         {@code MOD} and operand B is zero
     */
    public void setA(int val) {
        a = val;
        out = compute();
    }

    /**
     * Sets operand B and immediately recomputes the ALU output and flags.
     *
     * @param val the new value for operand B
     * @throws ArithmeticException if the operator is {@code DIV} or
     *         {@code MOD} and {@code val} is zero
     */
    public void setB(int val) {
        b = val;
        out = compute();
    }

    /**
     * Sets the operation and immediately recomputes the ALU output and flags.
     *
     * @param op the arithmetic or bitwise operation to perform
     * @throws ArithmeticException if {@code op} is {@code DIV} or
     *         {@code MOD} and operand B is zero
     */
    public void setOperator(ArithmeticOperator op) {
        this.operator = op;
        out = compute();
    }
}
