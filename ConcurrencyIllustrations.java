import java.util.Comparator;
import java.util.List;
import java.util.concurrent.*;

/** Executable companion to Vikas Taank's illustrated Java concurrency series. */
public class ConcurrencyIllustrations {
    // BEGIN shutdown
    static void shutdownAndAwaitTermination(ExecutorService pool) {
        pool.shutdown();
        try {
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
                cancelPending(pool.shutdownNow());
                if (!pool.awaitTermination(5, TimeUnit.SECONDS))
                    System.err.println("Executor did not terminate");
            }
        } catch (InterruptedException e) {
            cancelPending(pool.shutdownNow());
            Thread.currentThread().interrupt();
        }
    }

    static void cancelPending(List<Runnable> tasks) {
        for (Runnable task : tasks)
            if (task instanceof Future<?> future) future.cancel(false);
    }
    // END shutdown

    // BEGIN cancellation
    static void coordinatedCancellation() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch interrupted = new CountDownLatch(1);
        Future<?> slow = pool.submit(() -> {
            started.countDown();
            try {
                Thread.sleep(30_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                interrupted.countDown();
            }
        });
        try {
            Future<?> failed = pool.submit(() -> {
                if (!started.await(5, TimeUnit.SECONDS))
                    throw new TimeoutException("Worker did not start");
                throw new IllegalStateException("Task failed");
            });
            try {
                failed.get(5, TimeUnit.SECONDS);
                throw new AssertionError("Expected failure");
            } catch (ExecutionException e) {
                check(e.getCause() instanceof IllegalStateException,
                      "Future captures the task exception");
                slow.cancel(true);
                check(interrupted.await(5, TimeUnit.SECONDS),
                      "Sibling cooperated with cancellation");
            }
        } finally {
            slow.cancel(true);
            shutdownAndAwaitTermination(pool);
        }
    }
    // END cancellation

    // BEGIN bounded
    static void boundedQueue() throws Exception {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
            1, 1, 0, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(1),
            new ThreadPoolExecutor.AbortPolicy()
        );
        CountDownLatch running = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        try {
            pool.execute(() -> {
                running.countDown();
                try { release.await(); }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            check(running.await(5, TimeUnit.SECONDS), "Worker started");
            pool.execute(() -> {}); // One task queued
            try {
                pool.execute(() -> {}); // No worker or queue capacity
                throw new AssertionError("Expected rejection");
            } catch (RejectedExecutionException expected) {
                check(pool.getQueue().size() == 1, "Queue remains bounded");
            }
        } finally {
            release.countDown();
            shutdownAndAwaitTermination(pool);
        }
    }
    // END bounded

    // BEGIN synchronous
    static void directHandoff() throws Exception {
        SynchronousQueue<String> queue = new SynchronousQueue<>();
        check(!queue.offer("no receiver"), "No storage capacity");
        ExecutorService pool = Executors.newSingleThreadExecutor();
        try {
            Future<String> receiver = pool.submit(() ->
                queue.poll(5, TimeUnit.SECONDS));
            check(queue.offer("work", 5, TimeUnit.SECONDS), "Handoff succeeded");
            check("work".equals(receiver.get(5, TimeUnit.SECONDS)),
                  "Consumer received the task");
        } finally {
            shutdownAndAwaitTermination(pool);
        }
    }
    // END synchronous

    // BEGIN priority
    record PrioritizedTask(int priority, long sequence, Runnable action)
            implements Runnable, Comparable<PrioritizedTask> {
        public void run() { action.run(); }
        public int compareTo(PrioritizedTask other) {
            int order = Integer.compare(priority, other.priority);
            return order != 0 ? order : Long.compare(sequence, other.sequence);
        }
    }

    static ThreadPoolExecutor priorityExecutor() {
        // Use execute(PrioritizedTask), not submit, which wraps the task.
        return new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
                                      new PriorityBlockingQueue<>());
    }

    static void priorityOrdering() {
        PriorityBlockingQueue<PrioritizedTask> queue =
            new PriorityBlockingQueue<>();
        queue.add(new PrioritizedTask(3, 0, () -> {}));
        queue.add(new PrioritizedTask(1, 1, () -> {}));
        queue.add(new PrioritizedTask(1, 2, () -> {}));
        check(queue.remove().sequence() == 1, "Highest priority first");
        check(queue.remove().sequence() == 2, "Tie broken by sequence");
        check(queue.remove().priority() == 3, "Lower priority last");
    }
    // END priority

    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        coordinatedCancellation();
        boundedQueue();
        directHandoff();
        priorityOrdering();
        System.out.println("All four concurrency checks passed.");
    }
}
