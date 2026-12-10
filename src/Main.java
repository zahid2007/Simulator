import java.io.FileNotFoundException;
import itumulator.executable.Program;

public class Main {

    public static void main(String[] args)
            throws FileNotFoundException {

        Program p = FileLoader.load("data/t1-2cde.txt");

        p.show();
    }
}