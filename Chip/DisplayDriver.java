package Chip;

import MemoryMappedComponents.BusDevice;
import Misc.VideoDisplay;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.Arrays;

public class DisplayDriver implements BusDevice {

    private final int width = 1920;
    private final int height = 1080;

    private final BufferedImage frameBuffer;
    private final int[] vram;
    private final int[] backBuffer;

    private final int[] dataLines;

    //I'm too lazy to implement enums soooooo;
    private final int XLOC = 0;
    private final int YLOC = 1;
    private final int COLOUR = 2; //ARGB: int value 
    private final int DRAW = 3;   //addr for draw line: 0 -> do nothing; 1 -> draw point; 2 -> draw line
    private final int FLUSH = 4;  //flushes the buffer to the screen
    private final int CLEAR = 5;  //clears the buffer
    private final int READ = 6;   //reads buffer and writes to the read line 
    private final int AUTO_INC = 7; //Automatically increments after drawin -> 1 to enable
    private final int X1LOC = 8;
    private final int Y1LOC = 9;
    private final int STATUS = 10; // 0 for off 1 for on

    private int dataIn;
    private int writeAddress;
    private boolean writeEnable;
    private int readAddress;

    private final Object monitorLock = new Object();
    private volatile VideoDisplay connectedMonitor;
    private volatile int status;

    public DisplayDriver() {
        this.frameBuffer = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        this.vram = ((DataBufferInt) frameBuffer.getRaster().getDataBuffer()).getData();
        this.backBuffer = new int[width * height];
        this.dataLines = new int[11];
    }

    @Override
    public void setWriteEnable(boolean value) {
        this.writeEnable = value;
    }

    @Override
    public void setWriteAddress(int localAddress) {
        this.writeAddress = localAddress;
    }

    @Override
    public void setDataIn(int dataIn) {
        this.dataIn = dataIn;
    }

    @Override
    public void clock() {
        if (!writeEnable) return;

        switch (writeAddress) {
            case XLOC -> {
                if (isValidFrameX(dataIn)) dataLines[XLOC] = dataIn;
            }
            case YLOC -> {
                if (isValidFrameY(dataIn)) dataLines[YLOC] = dataIn;
            }
            case X1LOC -> {
                if (isValidFrameX(dataIn)) dataLines[X1LOC] = dataIn;
            }
            case Y1LOC -> {
                if (isValidFrameY(dataIn)) dataLines[Y1LOC] = dataIn;
            }
            case COLOUR -> dataLines[COLOUR] = dataIn;
            case AUTO_INC -> dataLines[AUTO_INC] = (dataIn == 1) ? 1 : 0;
            case DRAW -> {
                dataLines[DRAW] = dataIn;
                if (dataIn == 1) {
                    drawPixel(dataLines[XLOC], dataLines[YLOC], dataLines[COLOUR]);
                    if (dataLines[AUTO_INC] == 1) {
                        advanceCursor();
                    }
                } else if (dataIn == 2) {
                    drawLine(dataLines[XLOC], dataLines[YLOC], dataLines[X1LOC], dataLines[Y1LOC], dataLines[COLOUR]);
                }
            }
            case FLUSH -> {
                if (dataIn == 1) {
                    System.arraycopy(backBuffer, 0, vram, 0, vram.length);
                    if (connectedMonitor != null) {
                        connectedMonitor.onFrameReady();
                    }
                }
            }
            case CLEAR -> {
                if (dataIn == 1) {
                    Arrays.fill(backBuffer, dataLines[COLOUR]);
                    dataLines[XLOC] = 0;
                    dataLines[YLOC] = 0;
                }
            }
            case READ -> {
                if (dataIn == 1) {
                    int index = dataLines[YLOC] * width + dataLines[XLOC];
                    dataLines[READ] = backBuffer[index];
                }
            }
            case STATUS -> {
                setStatus(dataIn == 1 ? 1 : 0);
            }
        }
    }

    private void setStatus(int value) {
        synchronized (monitorLock) {
            status = value;
            dataLines[STATUS] = value;
            if (connectedMonitor != null) {
                if (status == 1) {
                    connectedMonitor.on();
                } else {
                    connectedMonitor.off();
                }
            }
        }
    }

    private void drawPixel(int x, int y, int color) {
        if (isValidFrameX(x) && isValidFrameY(y)) {
            backBuffer[y * width + x] = color;
        }
    }

    private void advanceCursor() {
        dataLines[XLOC]++;
        if (dataLines[XLOC] >= width) {
            dataLines[XLOC] = 0;
            dataLines[YLOC]++;
            if (dataLines[YLOC] >= height) {
                dataLines[YLOC] = 0;
            }
        }
    }

    //Brezenham's line algorithm 
     private void drawLine(int x0, int y0, int x1, int y1, int color) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;

        while (true) {
            drawPixel(x0, y0, color);
            if (x0 == x1 && y0 == y1) break;
            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x0 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y0 += sy;
            }
        }
    }

    @Override
    public void setReadAddress(int localAddress) {
        this.readAddress = localAddress;
    }

    @Override
    public int getReadData() {
        if (!isValidAddress(readAddress)) {
            return 0;
        }
        return readAddress == STATUS ? status : dataLines[readAddress];
    }

    public void connectMonitor(VideoDisplay monitor){
        synchronized (monitorLock) {
            connectedMonitor = monitor;
            if (status == 1) {
                monitor.on();
            } else {
                monitor.off();
            }
        }
    }

    public BufferedImage getBufferedImage() {
        return frameBuffer;
    }

    private boolean isValidFrameX(int x) {
        return x >= 0 && x < width;
    }

    private boolean isValidFrameY(int y) {
        return y >= 0 && y < height;
    }

    private boolean isValidAddress(int address) {
        return address >= 0 && address < dataLines.length;
    }
}
