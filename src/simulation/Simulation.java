package simulation;

import java.util.PriorityQueue;
import java.util.concurrent.atomic.AtomicLong;

public class Simulation {
    private static final class Event implements Comparable<Event> {
        private final long time, sequence;
        private final Runnable action;
        private Event(long time, long sequence, Runnable action) {
            this.time = time; this.sequence = sequence; this.action = action;
        }

        public int compareTo(Event other) {
            int byTime = Long.compare(time, other.time);
            return byTime != 0 ? byTime : Long.compare(sequence, other.sequence);
        }
    }

    private final PriorityQueue<Event> events = new PriorityQueue<>();
    private long sequence = 0;
    private long now;

    public Simulation() { this(0); }

    public Simulation(long startTimeSeconds) {
        if (startTimeSeconds < 0) throw new IllegalArgumentException("Время не может быть отрицательным");
        this.now = startTimeSeconds;
    }

    public long now() { return now; }

    public void schedule(long at, Runnable action) {
        if (at < now) throw new IllegalArgumentException("Нельзя запланировать событие в прошлом");
        events.add(new Event(at, sequence++, action));
    }

    public void runUntil(long targetTime) {
        if (targetTime < now) throw new IllegalArgumentException("Нельзя перемотать симуляцию назад");
        while (!events.isEmpty() && events.peek().time <= targetTime) {
            Event event = events.remove();
            now = event.time;
            event.action.run();
        }
        now = targetTime;
    }

    public void run() {
        while (!events.isEmpty()) runUntil(events.peek().time);
    }

    public boolean hasEvents() { return !events.isEmpty(); }

    public String formatTime(long seconds) {
        return "%02d:%02d:%02d".formatted(seconds / 3600, (seconds % 3600) / 60, seconds % 60);
    }
}
