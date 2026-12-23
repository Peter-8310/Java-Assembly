package Peripherals;

import Memory.Register;
import MemoryMappedComponents.BusDevice;
import java.util.Random;

public class RandomNumberGenerator implements BusDevice{
    private final Register randValue;
    private final Random generator;

    public RandomNumberGenerator(){
        generator = new Random();
        randValue = new Register();
    }

    @Override
    public void setWriteEnable(boolean value){
        throw new IllegalArgumentException("RNG fault: read only");
    }
    @Override
    public void setWriteAddress(int localAddress){
        throw new IllegalArgumentException("RNG fault: read only");
    }

    @Override
    public void setDataIn(int dataIn){
        throw new IllegalArgumentException("RNG fault: read only");
        
    }
    @Override
    public void clock(){
        int dataIn = generator.nextInt(); 
        randValue.setDataIn(dataIn);
        randValue.setWriteEnable(true);
        randValue.clock();
        randValue.setWriteEnable(false);
    }

    @Override
    public void setReadAddress(int localAddress){}

    @Override
    public int getReadData(){
        clock();
        return randValue.getValue();
    }

}
