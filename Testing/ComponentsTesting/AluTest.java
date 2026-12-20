package Testing.ComponentsTesting;

import Components.ArithmeticLogicUnit;
import InstructionSet.ArithmeticOperator;
import Misc.Flag;

public class AluTest {
    private static int checks;

    public static void main(String[] args) {
        ArithmeticLogicUnit alu = new ArithmeticLogicUnit();

        log("Testing: Initial state");
        test(alu, 0, true, false, false, false);

        log("Testing: ADD");
        test(alu, ArithmeticOperator.ADD, 12, 5, 17, false, false, false, false);
        test(alu, ArithmeticOperator.ADD, -1, 1, 0, true, true, false, false);
        test(alu, ArithmeticOperator.ADD, Integer.MAX_VALUE, 1, Integer.MIN_VALUE, false, false, true, true);
        test(alu, ArithmeticOperator.ADD, -5, -7, -12, false, true, true, false);

        log("Testing: SUB");
        test(alu, ArithmeticOperator.SUB, 12, 5, 7, false, false, false, false);
        test(alu, ArithmeticOperator.SUB, 0, 1, -1, false, true, true, false);
        test(alu, ArithmeticOperator.SUB, Integer.MIN_VALUE, 1, Integer.MAX_VALUE, false, false, false, true);
        test(alu, ArithmeticOperator.SUB, 42, 42, 0, true, false, false, false);

        log("Testing: MUL");
        test(alu, ArithmeticOperator.MUL, -7, 6, -42, false, false, true, false);
        test(alu, ArithmeticOperator.MUL, Integer.MAX_VALUE, 2, -2, false, false, true, true);
        test(alu, ArithmeticOperator.MUL, Integer.MIN_VALUE, -1, Integer.MIN_VALUE, false, false, true, true);

        log("Testing: DIV");
        test(alu, ArithmeticOperator.DIV, 21, 3, 7, false, false, false, false);
        testArithmeticException(alu, ArithmeticOperator.DIV);
        test(alu, ArithmeticOperator.DIV, Integer.MIN_VALUE, -1, Integer.MIN_VALUE, false, false, true, true);
        test(alu, ArithmeticOperator.DIV, 42, 2, 21, false, false, false, false);

        log("Testing: MOD");
        test(alu, ArithmeticOperator.MOD, 17, 5, 2, false, false, false, false);
        testArithmeticException(alu, ArithmeticOperator.MOD);
        test(alu, ArithmeticOperator.MOD, Integer.MIN_VALUE, -1, 0, true, false, false, false);

        log("Testing: AND");
        test(alu, ArithmeticOperator.AND, 0xF0, 0xCC, 0xC0, false, false, false, false);
        test(alu, ArithmeticOperator.AND, 0xF0, 0x0F, 0, true, false, false, false);

        log("Testing: OR");
        test(alu, ArithmeticOperator.OR, 0xF0, 0x0C, 0xFC, false, false, false, false);

        log("Testing: NAND");
        test(alu, ArithmeticOperator.NAND, 0, 0, -1, false, false, true, false);

        log("Testing: NOR");
        test(alu, ArithmeticOperator.NOR, 0, 0, -1, false, false, true, false);

        log("Testing: XOR");
        test(alu, ArithmeticOperator.XOR, 0xAA, 0xAA, 0, true, false, false, false);
        test(alu, ArithmeticOperator.XOR, 0xAA, 0x55, 0xFF, false, false, false, false);

        log("All ALU tests passed (" + checks + " checks).");
    }

    private static void test(ArithmeticLogicUnit alu, ArithmeticOperator operator, int a, int b, int output, boolean zero, boolean carry, boolean negative, boolean overflow) {
        alu.setOperator(operator);
        alu.setA(a);
        alu.setB(b);

        check(operator + " output", alu.getOutput() == output);
        check(operator + " zero flag", alu.getFlag(Flag.ZERO) == zero);
        check(operator + " carry flag", alu.getFlag(Flag.CARRY) == carry);
        check(operator + " negative flag", alu.getFlag(Flag.NEGATIVE) == negative);
        check(operator + " overflow flag", alu.getFlag(Flag.OVERFLOW) == overflow);
    }

    private static void test(ArithmeticLogicUnit alu, int output, boolean zero, boolean carry, boolean negative, boolean overflow) {
        check("initial output", alu.getOutput() == output);
        check("initial zero flag", alu.getFlag(Flag.ZERO) == zero);
        check("initial carry flag", alu.getFlag(Flag.CARRY) == carry);
        check("initial negative flag", alu.getFlag(Flag.NEGATIVE) == negative);
        check("initial overflow flag", alu.getFlag(Flag.OVERFLOW) == overflow);
    }

    private static void testArithmeticException(ArithmeticLogicUnit alu, ArithmeticOperator operator) {
        alu.setB(1);
        alu.setOperator(operator);
        alu.setA(17);

        try {
            alu.setB(0);
        } catch (ArithmeticException expected) {
            checks++;
            log(operator + " by zero correctly threw ArithmeticException");
            alu.setB(1);
            return;
        }

        throw new AssertionError(operator + " by zero did not throw ArithmeticException");
    }

    private static void check(String description, boolean passed) {
        checks++;
        if (!passed) {
            throw new AssertionError(description + " failed");
        }
    }

    private static void log(String message) {
        System.out.println(message);
    }
}
