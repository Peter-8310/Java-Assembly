package Components;
import Instructions.Instruction;

public class InstructionMemory {
    private int address;
    private Instruction[] instructions;

    public InstructionMemory(int address) {
        this.address = address;
    }

    public void setAddress(int address){
        this.address = address;
    }

    public void loadInstructions(Instruction[] instructions){
        this.instructions = instructions;
    }

    public Instruction getInstruction() {
        return instructions[address];
    }
}
