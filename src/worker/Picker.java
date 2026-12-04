package worker;

public class Picker extends Worker {
    public static final int SECONDS_PER_ITEM = 45;

    public Picker(String name) { super(name); }

    public long estimatePickingSeconds(int itemCount) {
        if (itemCount < 0) throw new IllegalArgumentException("Количество не может быть отрицательным");
        return (long) itemCount * SECONDS_PER_ITEM;
    }
}
