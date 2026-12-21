package Testing.InstructionsTesting;

import Components.ArithmeticLogicUnit;
import Components.CallStack;
import Components.ControlUnit;
import Components.DataMemory;
import Components.InstructionMemory;
import Components.ProgramCounter;
import Components.RegisterFile;
import InstructionSet.ControlOperator;
import Instructions.ControlInstruction;
import Instructions.Instruction;

public class ControlInstructionTest {
    public static void main(String[] args) {
        log("testing jump instructions");
        testJump();
        log("testing conditional jump instructions");
        testConditionalBranches();
        log("testing call and return instructions");
        testCallAndReturn();

    }

    private static void testJump() {
        ProgramCounter programCounter = new ProgramCounter(0);
        Instruction[] instructions = {new ControlInstruction(ControlOperator.JUMP, 3)};
        ControlUnit controlUnit = createControlUnit(instructions, programCounter, new ArithmeticLogicUnit());

        controlUnit.fetchAndExecute();
        check(programCounter.getAddress() == 3, "JUMP should set the program counter to its target");
    }

    private static void testConditionalBranches() {
        assertBranch(ControlOperator.JZ, new ArithmeticLogicUnit(), true, "JZ should branch when ZERO is set");

        ArithmeticLogicUnit nonZeroAlu = new ArithmeticLogicUnit();
        nonZeroAlu.setA(1);
        assertBranch(ControlOperator.JZ, nonZeroAlu, false, "JZ should not branch when ZERO is clear");

        ArithmeticLogicUnit negativeAlu = new ArithmeticLogicUnit();
        negativeAlu.setA(-1);
        assertBranch(ControlOperator.JN, negativeAlu, true, "JN should branch when NEGATIVE is set");

        ArithmeticLogicUnit carryAlu = new ArithmeticLogicUnit();
        carryAlu.setA(-1);
        carryAlu.setB(1);
        assertBranch(ControlOperator.JC, carryAlu, true, "JC should branch when CARRY is set");

        ArithmeticLogicUnit overflowAlu = new ArithmeticLogicUnit();
        overflowAlu.setA(Integer.MAX_VALUE);
        overflowAlu.setB(1);
        assertBranch(ControlOperator.JO, overflowAlu, true, "JO should branch when OVERFLOW is set");
    }

    private static void assertBranch(ControlOperator operator, ArithmeticLogicUnit alu, boolean shouldBranch, String message) {
        ProgramCounter programCounter = new ProgramCounter(0);
        ControlUnit controlUnit = createControlUnit(
                new Instruction[] {new ControlInstruction(operator, 3)},
                programCounter,
                alu);

        controlUnit.fetchAndExecute();
        int expectedAddress = shouldBranch ? 3 : 1;
        check(programCounter.getAddress() == expectedAddress, message);
    }

    private static void testCallAndReturn() {
        ProgramCounter programCounter = new ProgramCounter(0);
        ControlUnit controlUnit = createControlUnit(
                new Instruction[] {
                    new ControlInstruction(ControlOperator.CALL, 2),
                    new ControlInstruction(ControlOperator.HALT, -1),
                    new ControlInstruction(ControlOperator.RET, -1)
                },
                programCounter,
                new ArithmeticLogicUnit());

        controlUnit.fetchAndExecute();
        check(programCounter.getAddress() == 2, "CALL should jump to its target");

        controlUnit.fetchAndExecute();
        check(programCounter.getAddress() == 1, "RET should return to the instruction after CALL");

        controlUnit.fetchAndExecute();
        check(controlUnit.isHalted(), "The returned-to HALT instruction should halt the control unit");
    }

    private static ControlUnit createControlUnit(Instruction[] instructions, ProgramCounter programCounter, ArithmeticLogicUnit alu) {
        InstructionMemory instructionMemory = new InstructionMemory(0);
        instructionMemory.loadInstructions(instructions);

        ControlUnit controlUnit = new ControlUnit( 
                alu,
                new RegisterFile(4),
                new DataMemory(4),
                instructionMemory,
                programCounter,
                new CallStack(32)
            );
        return controlUnit;
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
    public static void log(String message){
        System.out.println(message);
    }
}
