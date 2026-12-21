package MemoryMappedComponents;

import java.util.ArrayList;
import java.util.List;

public class Bus implements BusDevice {
    private record MappedDevice(int start, int end, BusDevice device) {}
    private final List<MappedDevice> devices = new ArrayList<>();

    private boolean writeEnable;
    private int writeAddress;
    private int dataIn;
    private int readAddress;

    public void map(int startAddress, int size, BusDevice device) {
        devices.add(new MappedDevice(startAddress, startAddress + size - 1, device));
    }

    private MappedDevice resolve(int address) {
        for (MappedDevice entry : devices) {
            if (address >= entry.start() && address <= entry.end()) {
                return entry;
            }
        }
        throw new IllegalArgumentException("Unmapped bus address: " + address);
    }

    @Override
    public void setWriteEnable(boolean value) {
        this.writeEnable = value;
    }

    @Override
    public void setWriteAddress(int address) {
        this.writeAddress = address;
    }

    @Override
    public void setDataIn(int dataIn) {
        this.dataIn = dataIn;
    }

    @Override
    public void clock() {
        if (!writeEnable) return;

        // Address decoder: route write ONLY to the matching device
        MappedDevice target = resolve(writeAddress);
        int localOffset = writeAddress - target.start();

        target.device().setWriteAddress(localOffset);
        target.device().setDataIn(dataIn);
        target.device().setWriteEnable(true);
        target.device().clock();
        target.device().setWriteEnable(false);
    }

    @Override
    public void setReadAddress(int address) {
        this.readAddress = address;
        MappedDevice target = resolve(address);
        target.device().setReadAddress(address - target.start());
    }

    @Override
    public int getReadData() {
        MappedDevice target = resolve(readAddress);
        return target.device().getReadData();
    }
}
