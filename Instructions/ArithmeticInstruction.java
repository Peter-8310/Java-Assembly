package Instructions;

import Components.Operator;

public class ArithmeticInstruction extends Instruction {

    private final Operator operator;

    private final int a;
    private final int b;

    public ArithmeticInstruction(Operator operator, int operandA, int operandB) {
        this.operator = operator;
        a = operandA;
        b = operandB;
    }

    @Override
    public void execute(){
    // Empty for now until the control unit is finalised
    // TODO ControlUnit
    }

    @Override
    public String toString() {
        return "ArithmeticInstruction("+ operator.toString() +", " + a + ", "+ b + ")";
    }

}
