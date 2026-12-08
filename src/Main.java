import itumulator.executable.Program;

public class Main {

    public static void main(String[] args) {

        // Opretter en verden på 5x5 felter
        int size = 5;
        Program p = new Program(size, 800, 75);

        // Planter 3 græsobjekter tilfældigt i verdenen
        Grass.grassPlant(p, 3);

        // Viser simulationen
        p.show();
    }
}