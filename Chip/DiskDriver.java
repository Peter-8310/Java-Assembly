package Chip;
import Peripherals.DiskStorage;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Path;
/**
 * 
 * DiskDriver
 */
public class DiskDriver implements DiskStorage{
    private final Path filePath;
    private final int maxSize;

    public DiskDriver(Path filePath, int size){
        this.filePath = filePath.toAbsolutePath();
        this.maxSize = size;
    }

    @Override
    public int read(int address) throws IOException {
        validateAddress(address);
        try (RandomAccessFile file = new RandomAccessFile(filePath.toFile(), "r")){
            file.seek(address*Integer.BYTES);
            return file.readInt();
        } catch (IOException e){
            throw new IOException(e.getCause());
        }
    }

    @Override
    public void write(int address, int value) throws IOException {
        validateAddress(address);
        try (RandomAccessFile file = new RandomAccessFile(filePath.toFile(), "rw")){
            file.seek(address*Integer.BYTES);
            file.writeInt(value);
        } catch (IOException e){
            throw new IOException(e.getCause());
        }
    }

    private void validateAddress(int address){
        if (address < 0 || address >= maxSize){
            throw new IllegalArgumentException("Disk fault: address is out side of the accepted range");
        }
    }
}
