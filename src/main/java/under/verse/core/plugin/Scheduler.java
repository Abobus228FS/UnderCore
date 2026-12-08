package under.verse.core.plugin;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public final class Scheduler {
    
    private static final ConcurrentHashMap<Integer, Scheduler> map = new ConcurrentHashMap<>();
    private static final AtomicInteger idCounter = new AtomicInteger();
    private Consumer<Scheduler> task;
    private volatile boolean run = false;
    private long before;
    private long between;
    private long ticks;
    private final int id = idCounter.incrementAndGet();
    private volatile boolean cancel = false;
    private volatile boolean hi = false;
    private Type type;
    
    
    public Scheduler() {
        map.put(id, this);
    }
    
    public void runTaskTimer(final Runnable task, long before, long between) {
        if (run) throw new UnsupportedOperationException("Невозможно создать 2 задачи от 1 шедулера");
        this.task = (ignored) -> task.run();
        this.before = before;
        this.between = between;
        this.type = Type.TASK_TIMER;
        run = true;
    }
    public void runTaskTimer(Consumer<Scheduler> task, long before, long between) {
        if (run) throw new UnsupportedOperationException("Невозможно создать 2 задачи от 1 шедулера");
        this.task = task;
        this.before = before;
        this.between = between;
        this.type = Type.TASK_TIMER;
        run = true;
    }
    public void runTaskLater(Runnable task, long before) {
        if (run) throw new UnsupportedOperationException("Невозможно создать 2 задачи от 1 шедулера");
        this.task = (ignored) -> task.run();
        this.before = before;
        this.type = Type.TASK_LATER;
        run = true;
    }
    private void tick() {
        if (!run) return;
        if (cancel) {
            map.remove(this.id);
            return;
        }
        ticks++;
        if (hi) {
            if (ticks >= between) {
                ticks = 0;
                task.accept(this);
            }
        }
        else if (ticks >= before) {
            ticks = 0;
            hi = true;
            if (this.type == Type.TASK_LATER) cancel();
            task.accept(this);
        }
    }
    
    private static enum Type {
        TASK_TIMER,
        TASK_LATER;
    }
    
    public void cancel() { this.cancel = true; }
    public static void runTick() {
        map.forEach((ignored, task) -> task.tick());
    }
}
