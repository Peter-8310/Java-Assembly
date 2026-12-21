package Components;

import Memory.Clockable;
import Memory.Resetable;
import java.util.Stack;

/**
 * Implements a bounded call stack that can be pushed or popped by clocked
 * operations.
 * <p>
 * Set the input address and operation before calling {@link #clock()}.
 * Push behavior is selected with {@link #setPushPop(boolean)}.
 */
public class CallStack implements Clockable, Resetable{
    private final Stack<Integer> callStack;
    
    private int addrIn;
    private boolean enable;
    private boolean pushPop;
    private final int maxDepth;

    private int addrOut;

    /**
     * Creates a call stack with the specified maximum depth.
     *
     * @param maxDepth the maximum number of addresses that can be stored
     */
    public CallStack(int maxDepth){
        this.maxDepth = maxDepth; 
        callStack = new Stack<>();
    }

    /**
     * Sets the address used for the next push operation.
     *
     * @param instructionAddr the return or instruction address to store
     */
    public void setAddrIn(int instructionAddr) { addrIn = instructionAddr; }
    /**
     * Enables or disables stack operations performed by {@link #clock()}.
     *
     * @param enable {@code true} to allow a push or pop; {@code false} to
     *               ignore the operation
     */
    public void setEnable(boolean enable) { this.enable = enable; }
    /**
     * Selects whether the next clock performs a push or pop.
     *
     * @param value {@code true} to push {@code addrIn}; {@code false} to pop
     *              the top address
     */
    public void setPushPop(boolean value) { pushPop = value; }
    /**
     * Returns the address produced by the most recent pop operation.
     *
     * @return the popped address, or zero after construction or reset
     */
    public int getAddrOut() { return addrOut; }
    
    /**
     * Clears all stored addresses and resets the output address to zero.
     */
    @Override
    public void reset() {
        callStack.clear();
        addrOut = 0;
    }
    
    /**
     * Performs the pending push or pop operation if the stack is enabled.
     *
     * @throws IllegalStateException if a push exceeds the configured maximum
     *         depth or a pop occurs on an empty stack
     */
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
