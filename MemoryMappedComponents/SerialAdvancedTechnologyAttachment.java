package MemoryMappedComponents;

import Peripherals.DiskStorage;
import java.io.IOException;
import java.io.UncheckedIOException;

public class SerialAdvancedTechnologyAttachment implements BusDevice{
    //DATA -> int value;
    //ADDRESSES -> int value;
    //COMMAND -> 0:read, 1:write;
    //STATUS -> 0:idle, 1:complete, 2:error, 3:readOnly;

    private final int DATA = 0;
    private final int ADDRESS = 1;
    private final int COMMAND = 2;
    private final int STATUS = 3;

    private final int READ = 0;
    private final int WRITE = 1;


    private boolean writeEnable;
    private int writeAddress;
    private int dataIn;
    private int readAddress;

    private final DiskStorage diskTo;

    private final int[] dataLines; // Example size; define the register map


    public SerialAdvancedTechnologyAttachment(int size, DiskStorage deviceTo){
        dataLines = new int[size];
        diskTo = deviceTo;
    }
    
    @Override
    public void setWriteEnable(boolean value){
        writeEnable = value;
    }
    @Override
    public void setWriteAddress(int address){
        writeAddress = address;
    }
    @Override
    public void setDataIn(int dataIn){
        this.dataIn = dataIn;
    }

    @Override
    public void clock(){
        if (!writeEnable) return;
            
        if (writeAddress < 0 || writeAddress >= dataLines.length) {
            throw new IllegalArgumentException("Invalid device address: " + writeAddress);
        }

        if (writeAddress != COMMAND){
            dataLines[writeAddress] = dataIn;
            return;
        }

        try {    
            dataLines[COMMAND] = dataIn;
            
            switch(dataIn){
                case READ -> dataLines[DATA] = diskTo.read(dataLines[ADDRESS]);
                case WRITE -> diskTo.write(dataLines[ADDRESS], dataLines[DATA]);
            }
        } catch (IOException e) {
            dataLines[STATUS] = 2;
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void setReadAddress(int address){
        readAddress = address;
    }
    @Override
    public int getReadData(){
        return dataLines[readAddress];
    }

}