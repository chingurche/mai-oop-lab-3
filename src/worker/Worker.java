package worker;

import simulation.Simulation;

public abstract class Worker {
    public static final int HOURLY_RATE = 300;
    private final String name;
    private long shiftStart;
    private long shiftEnd;
    private long availableAt;
    private boolean shiftActive;
    private double earned;
    private double fines;

    protected Worker(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Имя работника обязательно");
        this.name = name;
    }

    public void startShift(long now, double hours) {
        if (hours <= 0) throw new IllegalArgumentException("Продолжительность смены должна быть положительной");
        if (shiftActive && now < shiftEnd) throw new IllegalStateException("Предыдущая смена ещё не закончилась");
        finishShiftIfNeeded(now);
        shiftStart = now;
        shiftEnd = now + Math.round(hours * 3600);
        availableAt = now;
        shiftActive = true;
    }
    public void startShift(Simulation simulation, double hours) {
        startShift(simulation.now(), hours);
        long scheduledEnd = shiftEnd;
        simulation.schedule(scheduledEnd, () -> finishShiftIfNeeded(simulation.now()));
    }
    public void finishShiftIfNeeded(long now) {
        if (shiftActive && now >= shiftEnd) {
            earned += (shiftEnd - shiftStart) / 3600.0 * HOURLY_RATE;
            shiftActive = false;
        }
    }

    public long getShiftEnd() { return shiftEnd; }
    public long getAvailableAt() { return availableAt; }
    public String getName() { return name; }
    public double getEarned() { return earned; }
    public double getFines() { return fines; }
    public double getNetPayment() { return earned - fines; }
    public boolean isOnShift(long now) { finishShiftIfNeeded(now); return shiftActive && now < shiftEnd; }
    public boolean canReserve(long now, long duration) {
        finishShiftIfNeeded(now);
        long start = Math.max(now, availableAt);
        return shiftActive && start + duration <= shiftEnd;
    }

    public long reserve(long now, long duration) {
        if (duration < 0 || !canReserve(now, duration)) throw new IllegalStateException("Работник недоступен: " + name);
        long start = Math.max(now, availableAt);
        availableAt = start + duration;
        return start;
    }
    public void cancelReservation(long now) {
        if (availableAt > now) availableAt = now;
    }
    protected void addFine(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Штраф должен быть положительным");
        fines += amount;
    }
    public String status(long now) {
        finishShiftIfNeeded(now);
        if (!shiftActive) return name + ": не на смене";
        if (availableAt > now) return name + ": занят до " + availableAt + " сек.";
        return name + ": свободен (смена до " + shiftEnd + " сек.)";
    }
}
