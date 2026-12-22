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

    public DiskDriver(Path filePath){
        this.filePath = filePath.toAbsolutePath();
    }

    @Override
    public int read(int address) throws IOException {
        try (RandomAccessFile file = new RandomAccessFile(filePath.toFile(), "r")){
            file.seek(address*Integer.BYTES);
            return file.readInt();
        } catch (IOException e){
            throw new IOException(e.getCause());
        }
    }

    @Override
    public void write(int address, int value) throws IOException {
        try (RandomAccessFile file = new RandomAccessFile(filePath.toFile(), "rw")){
            file.seek(address*Integer.BYTES);
            file.writeInt(value);
        } catch (IOException e){
            throw new IOException(e.getCause());
        }
    }
}
