import itumulator.world.*;
import org.junit.jupiter.api.Test;

import java.io.FileNotFoundException;

import static org.junit.jupiter.api.Assertions.*;


public class ClassTest {

                                /* THEME 1 */

        /**
         * Checks that the first grass scenario starts with three grass tiles
         */
        @Test
        public void loadsT1_1a() throws FileNotFoundException {
            checkScenario("t1-1a.txt", 5, 3, 3, 0, 0, 0);
        }

        /**
         * Checks that the grass spread scenario starts with one grass tile
         */
        @Test
        public void loadsT1_1b() throws FileNotFoundException {
            checkScenario("t1-1b.txt", 10, 1, 1, 0, 0, 0);
        }

        /**
         * Checks that the scenario starts with one rabbit and the requested grass range
         */
        @Test
        public void loadsT1_1c() throws FileNotFoundException {
            checkScenario("t1-1c.txt", 10, 20, 30, 1, 1, 0);
        }

        /**
         * Checks that the scenario starts with one rabbit
         */
        @Test
        public void loadsT1_2a() throws FileNotFoundException {
            checkScenario("t1-2a.txt", 5, 0, 0, 1, 1, 0);
        }

        /**
         * Checks that the scenario starts with two rabbits
         */
        @Test
        public void loadsT1_2b() throws FileNotFoundException {
            checkScenario("t1-2b.txt", 5, 0, 0, 2, 2, 0);
        }

        /**
         * Checks that both random counts fall within their input ranges
         */
        @Test
        public void loadsT1_2cde() throws FileNotFoundException {
            checkScenario("t1-2cde.txt", 10, 3, 10, 2, 4, 0);
        }

        /**
         * Checks that the scenario starts with four rabbits
         */
        @Test
        public void loadsT1_2fg() throws FileNotFoundException {
            checkScenario("t1-2fg.txt", 15, 0, 0, 4, 4, 0);
        }

        /**
         * Checks that the scenario starts with one burrow and five rabbits
         */
        @Test
        public void loadsT1_3a() throws FileNotFoundException {
            checkScenario("t1-3a.txt", 15, 0, 0, 5, 5, 1);
        }

        /**
         * Checks the starting layout for the nonblocking burrow scenario
         */
        @Test
        public void loadsT1_3b() throws FileNotFoundException {
            checkScenario("t1-3b.txt", 15, 0, 0, 5, 5, 1);
        }

        /**
         * Checks the starting counts for the combined rabbit and burrow scenario
         */
        @Test
        public void loadsTf1_1() throws FileNotFoundException {
            checkScenario("tf1-1.txt", 15, 0, 0, 3, 7, 3);
        }

        /**
         * Checks the world size and initial object counts for one input file
         * @param fileName the name of the input file
         * @param expectedSize the expected world size
         * @param minGrass the minimum expected grass count
         * @param maxGrass the maximum expected grass count
         * @param minRabbits the minimum expected rabbit count
         * @param maxRabbits the maximum expected rabbit count
         * @param expectedBurrows the expected burrow count
         */
        private void checkScenario(String fileName, int expectedSize,
                                   int minGrass, int maxGrass,
                                   int minRabbits, int maxRabbits,
                                   int expectedBurrows) throws FileNotFoundException {
            World world = FileLoader.load("data/" + fileName).getWorld();

            int grass = 0;
            int rabbits = 0;
            int burrows = 0;

            for (Object entity : world.getEntities().keySet()) {
                if (entity instanceof Grass) {
                    grass++;
                } else if (entity instanceof Rabbit) {
                    rabbits++;
                } else if (entity instanceof Burrow) {
                    burrows++;
                }
            }

            assertEquals(expectedSize, world.getSize(), fileName + " world size");
            assertTrue(grass >= minGrass && grass <= maxGrass,
                    fileName + " grass count was " + grass);
            assertTrue(rabbits >= minRabbits && rabbits <= maxRabbits,
                    fileName + " rabbit count was " + rabbits);
            assertEquals(expectedBurrows, burrows, fileName + " burrow count");
        }

                                /* THEME 2 */

    /**
     * Checks the single wolf scenario
     */
    @Test
    public void loadsT2_1ab() throws FileNotFoundException {
        World world = loadTheme2("t2-1ab.txt", 5);
        assertCount(world, Wolf.class, 1, 1);
    }

    /**
     * Checks the grass rabbit and wolf counts
     */
    @Test
    public void loadsT2_1c() throws FileNotFoundException {
        World world = loadTheme2("t2-1c.txt", 10);
        assertCount(world, Grass.class, 2, 7);
        assertCount(world, Rabbit.class, 2, 2);
        assertCount(world, Wolf.class, 1, 1);
    }

    /**
     * Checks the starting counts for three wolves and their prey
     */
    @Test
    public void loadsT2_2a() throws FileNotFoundException {
        World world = loadTheme2("t2-2a.txt", 15);
        assertCount(world, Grass.class, 8, 15);
        assertCount(world, Rabbit.class, 2, 5);
        assertCount(world, Wolf.class, 3, 3);
    }

    /**
     * Checks that both wolf lines contribute to the total count
     */
    @Test
    public void loadsT2_3a() throws FileNotFoundException {
        World world = loadTheme2("t2-3a.txt", 25);
        assertCount(world, Grass.class, 8, 15);
        assertCount(world, Wolf.class, 6, 6);
    }

    /**
     * Checks that the bear starts at the specified location
     */
    @Test
    public void loadsT2_4a() throws FileNotFoundException {
        World world = loadTheme2("t2-4a.txt", 7);
        assertCount(world, Grass.class, 10, 15);
        assertCount(world, Bear.class, 1, 1);
        assertTrue(world.getTile(new Location(3, 5)) instanceof Bear);
    }

    /**
     * Checks that both bear lines contribute to the total count
     */
    @Test
    public void loadsT2_4b() throws FileNotFoundException {
        World world = loadTheme2("t2-4b.txt", 25);
        assertCount(world, Grass.class, 10, 15);
        assertCount(world, Rabbit.class, 5, 7);
        assertCount(world, Wolf.class, 2, 4);
        assertCount(world, Bear.class, 2, 2);
    }

    /**
     * Checks the bear location and the starting prey count
     */
    @Test
    public void loadsT2_5a() throws FileNotFoundException {
        World world = loadTheme2("t2-5a.txt", 25);
        assertCount(world, Grass.class, 10, 15);
        assertCount(world, Rabbit.class, 5, 7);
        assertCount(world, Bear.class, 1, 1);
        assertTrue(world.getTile(new Location(12, 15)) instanceof Bear);
    }

    /**
     * Checks the berry bush count and the bear location
     */
    @Test
    public void loadsT2_6a() throws FileNotFoundException {
        World world = loadTheme2("t2-6a.txt", 15);
        assertCount(world, Grass.class, 10, 15);
        assertCount(world, BerryBush.class, 7, 12);
        assertCount(world, Bear.class, 1, 1);
        assertTrue(world.getTile(new Location(8, 4)) instanceof Bear);
    }

    /**
     * Checks the starting counts for eight wolves and their prey
     */
    @Test
    public void loadsTf2_1() throws FileNotFoundException {
        World world = loadTheme2("tf2-1.txt", 15);
        assertCount(world, Grass.class, 3, 3);
        assertCount(world, Rabbit.class, 2, 10);
        assertCount(world, Wolf.class, 8, 8);
    }

    /**
     * Checks that both bears start at their specified locations
     */
    @Test
    public void loadsTf2_2() throws FileNotFoundException {
        World world = loadTheme2("tf2-2.txt", 15);
        assertCount(world, Grass.class, 10, 15);
        assertCount(world, Bear.class, 2, 2);
        assertTrue(world.getTile(new Location(8, 4)) instanceof Bear);
        assertTrue(world.getTile(new Location(3, 5)) instanceof Bear);
    }

    /**
     * Checks the starting counts in the mixed predator scenario
     */
    @Test
    public void loadsTf2_4() throws FileNotFoundException {
        World world = loadTheme2("tf2-4.txt", 15);
        assertCount(world, Grass.class, 10, 15);
        assertCount(world, Rabbit.class, 5, 7);
        assertCount(world, Wolf.class, 4, 4);
        assertCount(world, Bear.class, 1, 1);
    }

    /**
     * Loads a theme 2 scenario and checks its world size
     * @param fileName the name of the input file
     * @param expectedSize the expected world size
     * @return the loaded world
     * @throws FileNotFoundException if the input file cannot be opened
     */
    private World loadTheme2(String fileName, int expectedSize)
            throws FileNotFoundException {
        World world = FileLoader.load("data/" + fileName).getWorld();
        assertEquals(expectedSize, world.getSize(), fileName + " world size");
        return world;
    }

    /**
     * Checks whether the number of entities of a type falls within a range
     * @param world the world containing the entities
     * @param type the class to count
     * @param min the minimum expected count
     * @param max the maximum expected count
     */
    private void assertCount(World world, Class<?> type, int min, int max) {
        int count = 0;

        for (Object entity : world.getEntities().keySet()) {
            if (type.isInstance(entity)) {
                count++;
            }
        }

        assertTrue(count >= min && count <= max,
                type.getSimpleName() + " count was " + count
                        + " expected " + min + " to " + max);
    }

                    /* THEME 3 */

    /**
     * Checks the starting carcass count
     */
    @Test
    public void loadsT3_1a() throws FileNotFoundException {
        World world = loadScenario("t3-1a.txt", 5);
        assertCount(world, Carcass.class, 2, 5);
    }

    /**
     * Checks the starting rabbit wolf and bear counts
     */
    @Test
    public void loadsT3_1b() throws FileNotFoundException {
        World world = loadScenario("t3-1b.txt", 8);
        assertCount(world, Rabbit.class, 1, 2);
        assertCount(world, Wolf.class, 2, 2);
        assertCount(world, Bear.class, 1, 1);
    }

    /**
     * Checks the starting rabbit and wolf counts
     */
    @Test
    public void loadsT3_1c() throws FileNotFoundException {
        World world = loadScenario("t3-1c.txt", 8);
        assertCount(world, Rabbit.class, 1, 2);
        assertCount(world, Wolf.class, 1, 1);
    }

    /**
     * Checks the combined count of carcasses with and without fungi
     */
    @Test
    public void loadsT3_2ab() throws FileNotFoundException {
        World world = loadScenario("t3-2ab.txt", 12);
        assertCount(world, Rabbit.class, 2, 4);
        assertCount(world, Wolf.class, 2, 2);
        assertCount(world, Bear.class, 2, 2);
        assertCount(world, Grass.class, 10, 10);
        assertCount(world, Carcass.class, 9, 14);
    }

    /**
     * Checks the starting count of carcasses specified with fungi
     */
    @Test
    public void loadsTf3_1a() throws FileNotFoundException {
        World world = loadScenario("tf3-1a.txt", 5);
        assertCount(world, Carcass.class, 5, 8);
    }

    /**
     * Checks the total animal counts including the cordyceps entries
     */
    @Test
    public void loadsTf3_2a() throws FileNotFoundException {
        World world = loadScenario("tf3-2a.txt", 12);
        assertCount(world, Grass.class, 10, 10);
        assertCount(world, Rabbit.class, 5, 7);
        assertCount(world, Wolf.class, 4, 8);
    }

    /**
     * Checks the mixed scenario including the cordyceps entries
     */
    @Test
    public void loadsTf3_3ab() throws FileNotFoundException {
        World world = loadScenario("tf3-3ab.txt", 12);
        assertCount(world, Grass.class, 10, 10);
        assertCount(world, Rabbit.class, 5, 9);
        assertCount(world, Wolf.class, 5, 5);
        assertCount(world, Bear.class, 1, 1);
    }


}

