import java.io.FileNotFoundException;
import itumulator.executable.Program;

public class Main {

    public static void main(String[] args)
            throws FileNotFoundException {

        //Tema 1  txt file 1
        //Program p = FileLoader.load("data/t1-1a.txt");

        //Tema 2 txt file 1
        Program p = FileLoader.load("data/t2-2a.txt");

        p.show();
    }
}