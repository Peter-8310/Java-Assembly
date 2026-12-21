package Components;

import Memory.Register;

/**
 * Stores a fixed set of registers and provides two read ports and one write
 * port.
 * <p>
 * Register reads are available immediately. A write is applied only when
 * {@link #clock()} is called while writing is enabled.
 */
public class RegisterFile {
    private final Register[] registers;

    private boolean writeEnable;
    private int writeAddress;
    private int dataIn;

    private int readAddress1;
    private int readAddress2;

    /**
     * Creates a register file containing the requested number of registers.
     * Every register is initialized through its {@link Register} default state,
     * writing is disabled, and read/write addresses default to zero.
     *
     * @param nRegisters the number of registers to create
     * @throws IllegalArgumentException if {@code nRegisters} is zero or negative
     */
    public RegisterFile(int nRegisters) {
        if (nRegisters <= 0) {
            throw new IllegalArgumentException("Number of registers must be positive.");
        }
        this.registers = new Register[nRegisters];
        for (int i = 0; i < nRegisters; i++) {
            this.registers[i] = new Register();
        }
        this.writeEnable = false;
    }

    /**
     * Selects the register for the first read port.
     *
     * @param registerAddress the index of the register to read
     * @throws IllegalArgumentException if {@code registerAddress} is outside
     *         the range of this register file
     */
    public void setReadAddress1(int registerAddress) {
        validateAddress(registerAddress);
        this.readAddress1 = registerAddress;
    }

    /**
     * Returns the value currently selected by the first read port.
     *
     * @return the value stored in the selected register
     */
    public int getReadData1() {
        return registers[readAddress1].getValue();
    }

    /**
     * Selects the register for the second read port.
     *
     * @param registerAddress the index of the register to read
     * @throws IllegalArgumentException if {@code registerAddress} is outside
     *         the range of this register file
     */
    public void setReadAddress2(int registerAddress) {
        validateAddress(registerAddress);
        this.readAddress2 = registerAddress;
    }

    /**
     * Returns the value currently selected by the second read port.
     *
     * @return the value stored in the selected register
     */
    public int getReadData2() {
        return registers[readAddress2].getValue();
    }

    /**
     * Enables or disables register writes performed by {@link #clock()}.
     *
     * @param value {@code true} to allow a write; {@code false} to ignore writes
     */
    public void setWriteEnable(boolean value) {
        this.writeEnable = value;
    }

    /**
     * Selects the register that receives data on the next clock cycle.
     *
     * @param registerAddress the index of the register to write
     * @throws IllegalArgumentException if {@code registerAddress} is outside
     *         the range of this register file
     */
    public void setWriteAddress(int registerAddress) {
        validateAddress(registerAddress);
        this.writeAddress = registerAddress;
    }

    /**
     * Sets the value to write if the register file is clocked while writing is
     * enabled.
     *
     * @param dataIn the value to store
     */
    public void setDataIn(int dataIn) {
        this.dataIn = dataIn;
    }

    /**
     * Applies the pending write operation if writing is enabled.
     * <p>
     * The selected register receives {@code dataIn} and updates its stored
     * value. If writing is disabled, this method performs no operation.
     */
    public void clock() {
        if (writeEnable) {
            registers[writeAddress].setWriteEnable(true);
            registers[writeAddress].setDataIn(dataIn);
            registers[writeAddress].clock();
            registers[writeAddress].setWriteEnable(false);
        }
    }

    /**
     * Checks whether a register address is within the register file.
     *
     * @param address the register index to validate
     * @throws IllegalArgumentException if {@code address} is outside the valid
     *         address range
     */
    private void validateAddress(int address) {
        if (address < 0 || address >= registers.length){
            throw new IllegalArgumentException("Invalid register address: " + address);
        }
    }
}
