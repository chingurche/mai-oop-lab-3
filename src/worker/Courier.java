package worker;

import location.Location;

import java.util.Random;

public class Courier extends Worker {
    public static final int SECONDS_PER_DISTANCE_UNIT = 30;
    public static final int LEAVE_WAREHOUSE_SECONDS = 60;
    public static final int HANDOVER_SECONDS = 60;
    public static final double NO_SHOW_FINE = 500;
    private final double noShowProbability;
    private final Random random;

    public Courier(String name, double noShowProbability, long randomSeed) {
        super(name);
        if (noShowProbability < 0 || noShowProbability > 1) throw new IllegalArgumentException("Вероятность должна быть от 0 до 1");
        this.noShowProbability = noShowProbability;
        this.random = new Random(randomSeed);
    }
    public long travelSeconds(Location from, Location to) {
        return (long)Math.ceil(Location.distanceBetween(from, to) * SECONDS_PER_DISTANCE_UNIT);
    }
    public long deliverySeconds(Location warehouse, Location customer) {
        return LEAVE_WAREHOUSE_SECONDS + travelSeconds(warehouse, customer) + HANDOVER_SECONDS;
    }
    public boolean willShowUp() { return random.nextDouble() >= noShowProbability; }
    public void fineForNoShow() { addFine(NO_SHOW_FINE); }
}
