package Components;

import Memory.Clockable;
import Memory.Resetable;
import java.util.Stack;

public class CallStack implements Clockable, Resetable{
    private final Stack<Integer> callStack;
    
    private int addrIn;
    private boolean enable;
    private boolean pushPop;
    private final int maxDepth;

    private int addrOut;

    public CallStack(int maxDepth){
        this.maxDepth = maxDepth; 
        callStack = new Stack<>();
    }
    public CallStack(){
        this(32);
    }

    public void setAddrIn(int instructionAddr) { addrIn = instructionAddr; }
    public void setEnable(boolean enable) { this.enable = enable; }
    public void setPushPop(boolean value) { pushPop = value; }
    public int getAddrOut() { return addrOut; }
    
    @Override
    public void reset() {
        callStack.clear();
        addrOut = 0;
    }
    
    @Override
    public void clock() {
        if (!enable) return;

        if (pushPop) {
            if (callStack.size() < maxDepth) {
                callStack.push(addrIn);
            } else {
                throw new IllegalStateException("Call stack fault: overflow");
            }
        } else {
            if (!callStack.isEmpty()) {
                addrOut = callStack.pop();
            } else {
                throw new IllegalStateException("Call stack fault: underflow");
            }
        }
    }
}
