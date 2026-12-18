package Components;

import Memory.Register;

public class RegisterFile {
    private final Register[] registers;

    private boolean writeEnable;
    private int writeAddress;
    private int dataIn;

    private int readAddress1;
    private int readAddress2;

    public RegisterFile(int nRegisters) {
        if (nRegisters <= 0) {
            throw new IllegalArgumentException("Number of registers must be positive.");
        }
        this.registers = new Register[nRegisters];
        for (int i = 0; i < nRegisters; i++) {
            this.registers[i] = new Register();
        }
        this.writeEnable = false;
    }

    public void setReadAddress1(int registerAddress) {
        validateAddress(registerAddress);
        this.readAddress1 = registerAddress;
    }

    public int getReadData1() {
        return registers[readAddress1].getValue();
    }

    public void setReadAddress2(int registerAddress) {
        validateAddress(registerAddress);
        this.readAddress2 = registerAddress;
    }

    public int getReadData2() {
        return registers[readAddress2].getValue();
    }

    public void setWriteEnable(boolean value) {
        this.writeEnable = value;
    }

    public void setWriteAddress(int registerAddress) {
        validateAddress(registerAddress);
        this.writeAddress = registerAddress;
    }

    public void setDataIn(int dataIn) {
        this.dataIn = dataIn;
    }

    public void clock() {
        if (writeEnable) {
            registers[writeAddress].setWriteEnable(true);
            registers[writeAddress].setDataIn(dataIn);
            registers[writeAddress].clock();
            registers[writeAddress].setWriteEnable(false);
        }
    }

    private void validateAddress(int address) {
        if (address < 0 || address >= registers.length){
            throw new IllegalArgumentException("Invalid register address: " + address);
        }
    }
}
