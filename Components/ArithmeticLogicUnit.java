package Components;

public class ArithmeticLogicUnit {
    private int a;
    private int b;

    private int out;

    private boolean zeroFlag;
    private boolean carryFlag;
    private boolean negativeFlag;
    private boolean overflowFlag;

    private Operator operator;

    public ArithmeticLogicUnit() {
        a = 0;
        b = 0;
        out = 0;

        zeroFlag = true;
        carryFlag = false;
        negativeFlag = false;
        overflowFlag = false;
    }
    
    private int execute() {
        int val = switch (operator) {
            case Operator.ADD -> a + b;
            case Operator.SUB -> a - b;
            case Operator.MUL -> a * b;
            case Operator.DIV -> a / b;
            case Operator.MOD -> a % b;
            case Operator.AND -> a & b;
            case Operator.OR -> a | b;
            case Operator.NAND -> ~(a & b);
            case Operator.NOR -> ~(a | b);
            case Operator.XOR -> a ^ b;
        };
        setFlags(val);
        return val;
    }

    private void setFlags(int val){
        //0x80000000 is the hexadeicimal for the number (1 << 32) - 1 rightshifted 32 times
        zeroFlag = (val == 0);
        negativeFlag = ((val & 0x80000000)!=0);

        

        switch (operator){
            case Operator.ADD -> {
                overflowFlag = ((~(a ^ b) & (a ^ val) & 0x80000000) != 0);
                
                long sum = (long)a + (long)b;
                carryFlag = ((sum)>>>32)!=0;

            } case Operator.SUB -> {
                overflowFlag = Integer.compareUnsigned(a, b) < 0;

                long sum = (long)a + (long)b;
                carryFlag = ((sum)>>>32)!=0;

            } case Operator.MUL -> {
                long prod = (long)a + (long)b;
                overflowFlag = (prod^(prod>>>32))!=0;
            } default ->{
                carryFlag = false;
                overflowFlag = false;
            }

        }
    }

    public int getOutput(){
        return out;
    }

    public boolean getFlag(Flag flag){
        return switch(flag){
            case Flag.ZERO -> zeroFlag;
            case Flag.CARRY -> carryFlag;
            case Flag.NEGATIVE -> negativeFlag;
            case Flag.OVERFLOW -> overflowFlag;
        };
    }

    public void setA(int val){
        a = val;
        out = execute();
    }

    public void setB(int val){
        b = val;
        out = execute();
    }
}
