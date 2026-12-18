package Components;
import Memory.Register;

public class DataMemory {
    private final Register[] registers;

    private boolean writeEnable;
    private int writeAddress;
    private int dataIn;

    private int readAddress;

    public DataMemory(int nRegisters){
        if (nRegisters <= 0) {
            throw new IllegalArgumentException("Number of registers must be positive.");
        }
        registers = new Register[nRegisters];
        for (int i = 0; i < nRegisters; i++) {
            registers[i] = new Register();
        }
        writeEnable = false;
        writeAddress = 0;
        readAddress = 0;
    }

    public void setWriteEnable(boolean value){
        writeEnable = value;
    }

    public void setWriteAddress(int registerAddress){
        validateAddress(registerAddress);
        writeAddress = registerAddress;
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

    public void setReadAddress(int readAddress){
        validateAddress(readAddress);
        this.readAddress = readAddress;
    }

    public int getReadData(){
        return registers[readAddress].getValue(); 
    }

    private void validateAddress(int address) {
        if (address < 0 || address >= registers.length) {
            throw new IllegalArgumentException("Invalid register address: " + address);
        }
    }
}
