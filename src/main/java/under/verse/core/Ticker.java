package under.verse.core;

import under.verse.core.plugin.Scheduler;

public final class Ticker {
    private Ticker() {}
    private static final int tps = UnderCore.getServerProperties().getInt("tick-per-second", 20);
    static {
        Logger.getLogger("Ticker").debug("Выбрана частота " + tps + " TPS");
        new Thread(() -> {
            while (true) {
                long millis = System.currentTimeMillis();
                long nano = System.nanoTime();
                try {
                    tick();
                    int tickTimeMs = 1000 / tps;
                    long[] timings = timings(tickTimeMs - (System.currentTimeMillis() - millis), tickTimeMs * 1000000 - (System.nanoTime() - nano));
                    if (timings[0] >= 0 && timings[1] >= 0) Thread.sleep(timings[0], (int) timings[1]);
                    else Logger.getLogger("Ticker").warning("Невозможно держать частоту " + tps + " TPS!");
                } catch (Throwable t) { Logger.getLogger().error("Произошла ошибка в главном потоке", t); }
            }
        }).start();
    }
    
    private static final long[] timings(long millis, long nano) {
        nano -= (millis * 1_000_000L);
        while (nano < 0 && millis > 0) {
            nano += 1_000_000L;
            millis--;
        }
        if (nano >= 1_000_000L) {
            long extraMillis = nano / 1_000_000L;
            nano %= 1_000_000L;
            millis += extraMillis;
        }
        return new long[]{ millis, nano };
    }
    
    private static void tick() {
        Scheduler.runTick();
    }
    
}
