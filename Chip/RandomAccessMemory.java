package Chip;

import MemoryMappedComponents.*;

public class RandomAccessMemory implements BusDevice {
    private final int[] memory;
    private int writeAddress;
    private int readAddress;

    private int dataIn;
    private int dataOut;

    private boolean writeEnable;
    private boolean readEnable;

    public RandomAccessMemory(int size) {
        this.memory = new int[size];
        this.writeAddress = 0;
        this.readAddress = 0;
    }

    @Override
    public void setWriteEnable(boolean value) {
        writeEnable = value;
    }

    public void setReadEnable(boolean value) {
        readEnable = value;
    }

    @Override
    public void setWriteAddress(int address) {
        writeAddress = address;
    }

    @Override
    public void setDataIn(int value) {
        dataIn = value;
    }

    @Override
    public void setReadAddress(int address) {
        readAddress = address;
    }

    @Override
    public void clock() {
        if (readEnable) dataOut = isValidAddress(readAddress) ? memory[readAddress] : 0;
        if (writeEnable && isValidAddress(writeAddress)) memory[writeAddress] = dataIn;
    }

    @Override
    public int getReadData() {
        return dataOut;
    }

    private boolean isValidAddress(int address) {
        return address >= 0 && address < memory.length;
    }
}
