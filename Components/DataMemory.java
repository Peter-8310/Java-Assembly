package Components;
import Memory.Register;
import MemoryMappedComponents.*;

/**
 * Provides a fixed-size collection of addressable integer registers.
 * <p>
 * Reads are available immediately. Writes are applied only when
 * {@link #clock()} is called while writing is enabled.
 */
public class DataMemory implements BusDevice{
    private final Register[] registers;

    private boolean writeEnable;
    private int writeAddress;
    private int dataIn;

    private int readAddress;

    /**
     * Creates data memory containing {@code nRegisters} registers.
     *
     * @param nRegisters the number of registers to create
     * @throws IllegalArgumentException if {@code nRegisters} is zero or negative
     */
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

    /**
     * Enables or disables register writes performed by {@link #clock()}.
     *
     * @param value {@code true} to allow a write; {@code false} to ignore writes
     */
    @Override
    public void setWriteEnable(boolean value){
        writeEnable = value;
    }

    /**
     * Selects the register that receives data on the next clock.
     *
     * @param registerAddress the index of the register to write
     * @throws IllegalArgumentException if {@code registerAddress} is outside
     *         the range of this memory
     */
    @Override
    public void setWriteAddress(int registerAddress){
        validateAddress(registerAddress);
        writeAddress = registerAddress;
    }

    /**
     * Sets the value to write if the memory is clocked while writing is enabled.
     *
     * @param dataIn the value to store
     */
    @Override
    public void setDataIn(int dataIn) {
        this.dataIn = dataIn;
    }

    /**
     * Applies the pending write if writing is enabled.
     * <p>
     * If writing is disabled, this method performs no operation.
     */
    @Override
    public void clock() {
        if (writeEnable) {
            registers[writeAddress].setWriteEnable(true);
            registers[writeAddress].setDataIn(dataIn);
            registers[writeAddress].clock();
            registers[writeAddress].setWriteEnable(false);
        }
    }

    /**
     * Selects the register for read operations.
     *
     * @param readAddress the index of the register to read
     * @throws IllegalArgumentException if {@code readAddress} is outside the
     *         range of this memory
     */
    @Override
    public void setReadAddress(int readAddress){
        validateAddress(readAddress);
        this.readAddress = readAddress;
    }

    /**
     * Returns the value stored in the currently selected register.
     *
     * @return the current read data
     */
    @Override
    public int getReadData(){
        return registers[readAddress].getValue(); 
    }

    /**
     * Checks whether a memory address is within range.
     *
     * @param address the register index to validate
     * @throws IllegalArgumentException if {@code address} is outside the valid
     *         address range
     */
    private void validateAddress(int address) {
        if (address < 0 || address >= registers.length) {
            throw new IllegalArgumentException("Invalid register address: " + address);
        }
    }
}
