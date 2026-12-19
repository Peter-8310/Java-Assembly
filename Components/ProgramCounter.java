package Components;
import Memory.Register;

public final class ProgramCounter{
    private final Register address;
    private int addressIn;

    public ProgramCounter(int startAddress) {
        this.address = new Register();
        setAddress(startAddress);
        clock();
    }

    public int getAddress() {
        return this.address.getValue();
    }

    public void setAddress(int newAddress) {
        this.addressIn = newAddress;
    }

    public int fetchAndIncrement() { 
        int currentAddress = getAddress();
        addressIn = currentAddress + 1;
        return currentAddress;
    }

    public void clock() {
        this.address.setDataIn(this.addressIn);
        this.address.setWriteEnable(true);
        this.address.clock();
        this.address.setWriteEnable(false);
    }
}
