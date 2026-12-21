package Instructions;

import Components.ArithmeticLogicUnit;
import Components.CallStack;
import Components.ProgramCounter;
import Components.RegisterFile;
import InstructionSet.MemoryOperator;
import MemoryMappedComponents.BusDevice;

public class DataMovementInstruction extends Instruction{

    private final MemoryOperator opCode;
    private final int registerFromAddress;
    private final int registerInputValue;
    private final int registerToAddress;

    public DataMovementInstruction(MemoryOperator opCode, int registerFromAddress, int registerToAddress, int registerInputValue){
        if (opCode == null) {
            throw new IllegalArgumentException("Instruction opcode cannot be null.");
        }
        this.opCode = opCode;
        this.registerToAddress = registerToAddress;
        this.registerFromAddress = registerFromAddress;
        this.registerInputValue = registerInputValue;
    }

    @Override
    public void execute(RegisterFile registerFile, BusDevice memoryBus) {
        switch (opCode){
            case LOAD -> {
                registerFile.setReadAddress1(registerFromAddress);
                int memoryAddress = registerFile.getReadData1();

                memoryBus.setReadAddress(memoryAddress);
                int valueFrom = memoryBus.getReadData();
                
                registerFile.setWriteAddress(registerToAddress);
                registerFile.setDataIn(valueFrom);
                registerFile.setWriteEnable(true);
                registerFile.clock();
                registerFile.setWriteEnable(false);
            }

            case STORE -> {
                registerFile.setReadAddress1(registerFromAddress);
                registerFile.setReadAddress2(registerToAddress);

                int storeValue = registerFile.getReadData1();
                int memoryAddress = registerFile.getReadData2();

                memoryBus.setWriteAddress(memoryAddress);
                memoryBus.setDataIn(storeValue);
                memoryBus.setWriteEnable(true);
                memoryBus.clock();
                memoryBus.setWriteEnable(false);

            }

            case MOVE -> {
                registerFile.setReadAddress1(registerFromAddress);
                int value = registerFile.getReadData1();

                registerFile.setWriteAddress(registerToAddress);
                registerFile.setDataIn(value);
                registerFile.setWriteEnable(true);
                registerFile.clock();
                registerFile.setWriteEnable(false);
            }

            case INIT -> {
                registerFile.setWriteAddress(registerToAddress);
                registerFile.setDataIn(registerInputValue);
                registerFile.setWriteEnable(true);
                registerFile.clock();
                registerFile.setWriteEnable(false);
            }
        }
    }

    @Override
    public void execute(ArithmeticLogicUnit arithmeticLogicUnit, RegisterFile registerFile) {
        throw new UnsupportedOperationException("DataMovementInstruction does not execute with an arithmetic logic unit.");
    }

    @Override
    public void execute(ProgramCounter programCounter, CallStack callStack, ArithmeticLogicUnit ArithmeticLogicUnit) {
        throw new UnsupportedOperationException("DataMovementInstruction does not execute with a program counter.");
    }

    @Override
    public String toString(){
        if (opCode == MemoryOperator.INIT) {
            return "DataMovementInstruction(" + opCode + ", addressTo:" + registerToAddress + ", immediate:" + registerInputValue + ")";
        }
        return "DataMovementInstruction(" + opCode + ", addressFrom:" + registerFromAddress + ", addressTo" + registerToAddress + ")";
    }
}
