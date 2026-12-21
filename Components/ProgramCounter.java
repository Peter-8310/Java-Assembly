package Components;
import Memory.Register;

/**
 * Stores the address of the next instruction and supports advancing or
 * directly setting that address.
 * <p>
 * Address changes supplied by {@link #setAddress(int)} or
 * {@link #fetchAndIncrement()} are committed to the stored address only by
 * {@link #clock()}.
 */
public final class ProgramCounter{
    private final Register address;
    private int addressIn;

    /**
     * Creates a program counter and initializes it to {@code startAddress}.
     *
     * @param startAddress the initial instruction address
     */
    public ProgramCounter(int startAddress) {
        this.address = new Register();
        setAddress(startAddress);
        clock();
    }

    /**
     * Returns the current instruction address.
     *
     * @return the address stored by the program counter
     */
    public int getAddress() {
        return this.address.getValue();
    }

    /**
     * Sets the address that will be stored on the next clock.
     *
     * @param newAddress the address to assign
     */
    public void setAddress(int newAddress) {
        this.addressIn = newAddress;
    }

    /**
     * Returns the current address and schedules the following address.
     * <p>
     * The returned address is not incremented until {@link #clock()} commits
     * the new value.
     *
     * @return the current instruction address
     */
    public int fetchAndIncrement() { 
        int currentAddress = getAddress();
        addressIn = currentAddress + 1;
        return currentAddress;
    }

    /**
     * Commits the pending address to the program counter.
     */
    public void clock() {
        this.address.setDataIn(this.addressIn);
        this.address.setWriteEnable(true);
        this.address.clock();
        this.address.setWriteEnable(false);
    }
}
