package Instructions;

import Components.ArithmeticLogicUnit;
import Components.DataMemory;
import Components.RegisterFile;

public abstract class Instruction{
    public abstract void execute(ArithmeticLogicUnit arithmeticLogicUnit, RegisterFile registerFile);
    public abstract void execute(RegisterFile registerFile, DataMemory dataMemory);

    @Override
    public abstract String toString();

}