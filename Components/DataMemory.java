package Components;
import Memory.Register;

public class DataMemory {
    private final Register[] registers;
    private final int nRegisters;

    private boolean writeEnable;
    private int writeAdress;
    private int dataIn;

    public DataMemory(int nRegisters){
        if (nRegisters <= 0) {
            throw new IllegalArgumentException("Number of registers must be positive.");
        }
        this.nRegisters = nRegisters;
        registers = new Register[nRegisters];
        for (int i = 0; i < nRegisters; i++) {
            registers[i] = new Register();
        }
        writeEnable = false;
    }

    public void setWriteEnable(boolean value){
        writeEnable = value;
    }

}
