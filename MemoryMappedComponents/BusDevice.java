package MemoryMappedComponents;

public interface BusDevice {
    void setWriteEnable(boolean value);
    void setWriteAddress(int localAddress);
    void setDataIn(int dataIn);
    void clock();

    void setReadAddress(int localAddress);
    int getReadData();
}