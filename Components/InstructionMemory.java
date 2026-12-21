package Components;
import Instructions.Instruction;

/**
 * Stores instructions and provides address-based instruction lookup.
 * <p>
 * The address can be changed independently of the instruction array using
 * {@link #setAddress(int)}.
 */
public class InstructionMemory {
    private int address;
    private Instruction[] instructions;

    /**
     * Creates instruction memory with the specified initial address.
     *
     * @param startAddress the address selected initially
     */
    public InstructionMemory(int startAddress) {
        this.address = startAddress;
    }

    /**
     * Selects the address from which an instruction will be retrieved.
     *
     * @param address the instruction array index
     */
    public void setAddress(int address){
        this.address = address;
    }

    /**
     * Loads the instructions stored in this memory.
     *
     * @param instructions the instruction array in address order
     */
    public void loadInstructions(Instruction[] instructions){
        this.instructions = instructions;
    }

    /**
     * Returns the instruction at the currently selected address.
     *
     * @return the instruction at the current address
     * @throws NullPointerException if no instruction array has been loaded
     * @throws ArrayIndexOutOfBoundsException if the current address is outside
     *         the loaded instruction array
     */
    public Instruction getInstruction() {
        return instructions[address];
    }
}
