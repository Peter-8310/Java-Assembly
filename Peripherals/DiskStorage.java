package Peripherals;

import java.io.IOException;

public interface DiskStorage {
    int read(int address) throws IOException;
    void write(int address, int value) throws IOException;
}
