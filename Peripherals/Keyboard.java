package Peripherals;

import MemoryMappedComponents.BusDevice;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.concurrent.ConcurrentLinkedQueue;

public class Keyboard extends KeyAdapter implements BusDevice{
    //Queue but doesn't block runtime shenanegains
    private final ConcurrentLinkedQueue<Integer> keyBuffer = new ConcurrentLinkedQueue<>(); 
    
    private int readAddress = 0;
    private int writeAddress = 0;
    private int dataIn = 0;
    private boolean writeEnable = false;

    private int latchedKey = 0;
    private boolean hasLatchedKey = false;

    @Override
    public int getReadData() {
        switch (readAddress) {
            case 0 -> {
                return hasLatchedKey || !keyBuffer.isEmpty() ? 1 : 0;
            }
            case 1 -> {
                if (!hasLatchedKey) {
                    Integer key = keyBuffer.poll();
                    if (key != null) {
                        latchedKey = key;
                        hasLatchedKey = true;
                    }
                }
                return latchedKey;
            }
            default -> {
                return 0;
            }
        }
    }

    @Override
    public void setReadAddress(int localAddress) {
        this.readAddress = localAddress;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyChar() != KeyEvent.CHAR_UNDEFINED ? (int) e.getKeyChar() : e.getKeyCode(); // Fallback for arrows, F-keys, etc.
        System.out.println(code);
        if (keyBuffer.size() < 16) {
            keyBuffer.offer(code & 0xFFFF);
        }
    }

    @Override
    public void setWriteEnable(boolean value) {
        this.writeEnable = value;
    }

    @Override
    public void setWriteAddress(int localAddress) {
        validateAddress(localAddress);
        this.writeAddress = localAddress;
    }

    @Override
    public void setDataIn(int dataIn){
        this.dataIn = dataIn;
    }

    @Override
    public void clock() {
        if (readAddress == 1 && hasLatchedKey) {
            latchedKey = 0x00;
            hasLatchedKey = false;
        }

        if (writeEnable && writeAddress == 0 && (dataIn & 0x01) == 0) {
            keyBuffer.clear();
            latchedKey = 0x00;
            hasLatchedKey = false;
        }
    }

    private void validateAddress(int address){
        if (address != 0 || address != 1){
            throw new IllegalArgumentException("Keyboard fault: invalid address");
        }
    }
}
