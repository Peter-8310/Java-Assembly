package Memory;

import java.util.Random;

public class Register implements Clockable, Resetable{
    private int storedValue;

    private int dataIn;
    private boolean writeEnable;
    private boolean reset;

    public Register() {
        storedValue = new Random().nextInt();
    }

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
            reset = false;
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
