import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Scheduler stub: runs applyMonthlyInterest() on a fixed cadence.
 *
 * Usage example:
 *   MonthlyInterestJob job = new MonthlyInterestJob(bank);
 *   job.scheduleDaily();
 */
public class MonthlyInterestJob implements Runnable {
    private final Bank bank;
    private final ScheduledExecutorService executor;

    public MonthlyInterestJob(Bank bank) {
        this.bank = bank;
        this.executor = Executors.newSingleThreadScheduledExecutor();
    }

    @Override
    public void run() {
        bank.applyMonthlyInterest();
    }

    /**
     * Schedules applyMonthlyInterest() to run once per day.
     * Returns a ScheduledFuture you can cancel if needed.
     */
    public ScheduledFuture<?> scheduleDaily() {
        return executor.scheduleAtFixedRate(this, 0, 1, TimeUnit.DAYS);
    }

    /**
     * Shuts down the scheduler.
     */
    public void shutdown() {
        executor.shutdownNow();
    }
}
