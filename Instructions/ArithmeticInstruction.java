package Instructions;

import Components.ArithmeticLogicUnit;
import Components.CallStack;
import Components.ProgramCounter;
import Components.RegisterFile;
import InstructionSet.ArithmeticOperator;
import MemoryMappedComponents.BusDevice;

public class ArithmeticInstruction extends Instruction {

    private final ArithmeticOperator operator;

    private final int addressA;
    private final int addressB;

    private final int outputAddress;

    public ArithmeticInstruction(ArithmeticOperator operator, int registerAddressA, int registerAddressB, int outputAddress) {
        this.operator = operator;
        addressA = registerAddressA;
        addressB = registerAddressB;
        this.outputAddress = outputAddress; 
    }

    @Override
    public void execute(ArithmeticLogicUnit arithmeticLogicUnit, RegisterFile registerFile){
        registerFile.setReadAddress1(addressA);
        registerFile.setReadAddress2(addressB);

        arithmeticLogicUnit.setOperator(operator);
        arithmeticLogicUnit.setA(registerFile.getReadData1());
        arithmeticLogicUnit.setB(registerFile.getReadData2());

        registerFile.setWriteEnable(true);
        registerFile.setWriteAddress(outputAddress);
        registerFile.setDataIn(arithmeticLogicUnit.getOutput());
        registerFile.clock();
        registerFile.setWriteEnable(false);
    }

    @Override
    public void execute(RegisterFile registerFile, BusDevice memoryBus) {
        throw new UnsupportedOperationException("ArithmeticInstruction does not execute with data memory.");
    }

    @Override
    public void execute(ProgramCounter programCounter, CallStack callStack, ArithmeticLogicUnit ArithmeticLogicUnit){
        throw new UnsupportedOperationException("ArithmeticInstruction does not execute with a program counter");
    }

    @Override
    public String toString() {
        return "ArithmeticInstruction("+ operator.toString() +", addrA:" + addressA + ", addrB:"+ addressB + ", addrOut:"+ outputAddress + ")";
    }

}
