package Components;

import Memory.Register;

public class RegisterFile {
    private final Register[] registers;
    private final int nRegisters;

    private boolean writeEnable;
    private int writeAddress;
    private int dataIn;

    private int readAddress1;
    private int readAddress2;

    public RegisterFile(int nRegisters) {
        if (nRegisters <= 0) {
            throw new IllegalArgumentException("Number of registers must be positive.");
        }
        this.nRegisters = nRegisters;
        this.registers = new Register[nRegisters];
        for (int i = 0; i < nRegisters; i++) {
            this.registers[i] = new Register();
        }
        this.writeEnable = false;
    }

    public void setReadAddress1(int readAddress1) {
        validateAddress(readAddress1);
        this.readAddress1 = readAddress1;
    }

    public int getReadData1() {
        return registers[readAddress1].getValue();
    }

    public void setReadAddress2(int readAddress2) {
        validateAddress(readAddress2);
        this.readAddress2 = readAddress2;
    }

    public int getReadData2() {
        return registers[readAddress2].getValue();
    }

    public void setWriteEnable(boolean value) {
        this.writeEnable = value;
    }

    public void setWriteAddress(int writeAddress) {
        validateAddress(writeAddress);
        this.writeAddress = writeAddress;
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
        if (address < 0 || address >= nRegisters) {
            throw new IllegalArgumentException("Invalid register address: " + address);
        }
    }
}
