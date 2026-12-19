package Instructions;

import Components.ArithmeticLogicUnit;
import Components.DataMemory;
import Components.RegisterFile;
import Memory.MemoryInstructionSet;

public class DataMovementInstruction extends Instruction{

    private final MemoryInstructionSet opCode;
    private final int registerFromAddress;
    private final int registerInputValue;
    private final int registerToAddress;

    public DataMovementInstruction(MemoryInstructionSet opCode, int registerFromAddress, int registerToAddress, int registerInputValue){
        if (opCode == null) {
            throw new IllegalArgumentException("Instruction opcode cannot be null.");
        }
        this.opCode = opCode;
        this.registerToAddress = registerToAddress;
        this.registerFromAddress = registerFromAddress;
        this.registerInputValue = registerInputValue;
    }

    @Override
    public void execute(RegisterFile registerFile, DataMemory dataMemory) {
        switch (opCode){
            case LOAD -> {
                registerFile.setReadAddress1(registerFromAddress);
                int memoryAddress = registerFile.getReadData1();

                dataMemory.setReadAddress(memoryAddress);
                int valueFrom = dataMemory.getReadData();
                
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

                dataMemory.setWriteAddress(memoryAddress);
                dataMemory.setDataIn(storeValue);
                dataMemory.setWriteEnable(true);
                dataMemory.clock();
                dataMemory.setWriteEnable(false);

            }

            case MOV -> {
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
    public String toString(){
        if (opCode == MemoryInstructionSet.INIT) {
            return "DataMovementInstruction(" + opCode + ", " + registerFromAddress + ", "
                    + registerToAddress + ", immediate:" + registerInputValue + ")";
        }
        return "DataMovementInstruction(" + opCode + ", " + registerFromAddress + ", " + registerToAddress + ")";
    }
}
