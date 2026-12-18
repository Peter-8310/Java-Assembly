package Memory;

import java.util.Random;

public class Register implements Clockable, Resetable{
    // Internal state (Output Q)
    private int storedValue;

    // Input lines
    private int dataIn;
    private boolean writeEnable;
    private boolean reset;

    public Register() {
        storedValue = new Random().nextInt();
    }

    // --- Setters for Input Pins ---
    public void setDataIn(int dataIn) {
        this.dataIn = dataIn;
    }

    public void setWriteEnable(boolean writeEnable) {
        this.writeEnable = writeEnable;
    }

    public void setReset(boolean reset) {
        this.reset = reset;
    }
    @Override
    public void clock() {
         if (reset) {
            storedValue = 0;
        } else if (writeEnable) {
            storedValue = dataIn;
        }
    }

    public int getValue() {
        return storedValue;
    }

    @Override
    public void reset(){
        setReset(true);
    }
}
