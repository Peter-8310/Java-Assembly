package Instructions;

import Memory.MemoryInstructionSet;
import Memory.Register;

public class DataMovementInstruction extends Instruction{

    private final MemoryInstructionSet instruction;
    private Register registerFrom;
    private int registerInputValue;
    private final Register registerTo;

    public DataMovementInstruction(MemoryInstructionSet instruction, Register registerFrom, Register registerTo){
        switch (instruction) {
            case INIT ->  throw new IllegalArgumentException("Data fault: INIT is not valid for register-to-register operations");
            default -> {
                this.instruction = instruction;
                this.registerFrom = registerFrom;
                this.registerTo = registerTo;
            }
        }
    }

    public DataMovementInstruction(MemoryInstructionSet instruction, int registerInputValue, Register registerTo){
        switch (instruction){
            case INIT ->{
                this.instruction = instruction;
                this.registerInputValue = registerInputValue;
                this.registerTo = registerTo;
            }
            default -> throw new IllegalArgumentException("Data fault: " + instruction.toString() + " is not a valid register-to register operation");
        }
    }

    @Override
    public void execute() {
        switch(instruction){
            case INIT -> {
                registerTo.setDataIn(registerInputValue);
                registerTo.clock();
            }
            default -> {
                registerTo.setDataIn(registerFrom.getValue());
                registerTo.clock();
            }
        }
    }

    @Override
    public String toString(){
        return "DataMovementInstruction(" + instruction + ", " + registerFrom + ", " + registerTo + ")";
    }
}
