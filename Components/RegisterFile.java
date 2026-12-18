package Components;
import Memory.Register;

public class RegisterFile {
    private Register[] registers;
    private boolean writeEnable;

    private int writeAdress;
    private int dataIn;

    private final int nRegisters;

    public RegisterFile(int nRegisters){
        if (nRegisters <= 0) {
            throw new IllegalArgumentException("Number of registers must be positive.");
        }
        this.nRegisters = nRegisters;
        registers = new Register[nRegisters];
        for (int i = 0; i < nRegisters; i++){
            registers[i] = new Register();
        }
        writeEnable = false;
    }

    public void setWriteEnable(boolean value){
        writeEnable = value;
    }

    public int getRegisterValue(int registerAddress){
        if (registerAddress < 0 || registerAddress >= nRegisters){
            throw new IllegalArgumentException("Invalid register address: " + registerAddress);
        }
        return registers[registerAddress].getValue();
    }

    public void write(int registerAddress, int data){
        if (registerAddress < 0 || registerAddress >= nRegisters){
            throw new IllegalArgumentException("Invalid register address: " + registerAddress);
        }
        writeAdress = registerAddress;
        dataIn = data;
    }
    public void clock(){
        if (writeEnable){
            registers[writeAdress].setWriteEnable(true);
            registers[writeAdress].setDataIn(dataIn);
            registers[writeAdress].clock();
            registers[writeAdress].setWriteEnable(false);
        }
    }
}
