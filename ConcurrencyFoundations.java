import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Companion examples for Vikas Taank's Java concurrency visual atlas.
 * Requires Java 21+; no preview features or external dependencies.
 * Run: java ConcurrencyFoundations.java
 */
public class ConcurrencyFoundations {
    // A volatile signal safely publishes ordinary writes that precede it.
    static final class Publication {
        int data;
        volatile boolean ready;
        void publish(int value) { data = value; ready = true; }
        int read() throws InterruptedException {
            while (!ready) {
                if (Thread.currentThread().isInterrupted()) throw new InterruptedException();
                Thread.onSpinWait(); // demonstration only; prefer blocking coordination
            }
            return data;
        }
    }

    // The barrier forces both reads to happen before either write.
    static final class Race { volatile int count; }
    static int lostUpdate() throws Exception {
        Race race = new Race();
        CyclicBarrier bothRead = new CyclicBarrier(2);
        try (var pool = Executors.newFixedThreadPool(2)) {
            Callable<Void> increment = () -> {
                int previous = race.count;
                bothRead.await();
                race.count = previous + 1;
                return null;
            };
            var a = pool.submit(increment);
            var b = pool.submit(increment);
            a.get(); b.get();
        }
        return race.count;
    }

    static int atomicUpdate() throws Exception {
        var count = new AtomicInteger();
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = pool.submit(count::incrementAndGet);
            var b = pool.submit(count::incrementAndGet);
            a.get(); b.get();
        }
        return count.get();
    }

    static final class Account {
        private int balance;
        Account(int balance) { this.balance = balance; }
        synchronized boolean withdraw(int amount) {
            if (amount <= 0 || amount > balance) return false;
            balance -= amount;
            return true;
        }
        synchronized int balance() { return balance; }
    }

    record Person(String name, List<String> hobbies) {
        Person { hobbies = List.copyOf(hobbies); }
    }

    static int joinPublishes() throws InterruptedException {
        int[] result = {0};
        Thread worker = new Thread(() -> result[0] = 42);
        worker.start();
        worker.join();
        return result[0];
    }

    static boolean cooperativeCancel() throws InterruptedException {
        CountDownLatch started = new CountDownLatch(1);
        Thread worker = new Thread(() -> {
            started.countDown();
            try {
                Thread.sleep(30_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // cleanup, then exit
            }
        });
        worker.start();
        started.await();
        worker.interrupt();
        worker.join(2_000);
        return !worker.isAlive();
    }

    static List<Integer> composeAndCollect() {
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = CompletableFuture.supplyAsync(() -> 21, pool)
                       .thenApply(n -> n * 2);
            var b = CompletableFuture.supplyAsync(() -> 5, pool)
                       .thenCompose(n -> CompletableFuture.supplyAsync(() -> n + 1, pool));
            var futures = List.of(a, b);
            CompletableFuture.allOf(a, b).join();
            return futures.stream().map(CompletableFuture::join).toList();
        }
    }

    static String virtualThreads() throws Exception {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var a = executor.submit(() -> "customer");
            var b = executor.submit(() -> "orders");
            return a.get() + " + " + b.get();
        }
    }

    public static void main(String[] args) throws Exception {
        Publication publication = new Publication();
        Thread publisher = new Thread(() -> publication.publish(42));
        publisher.start();
        System.out.println("Safe publication: " + publication.read());
        publisher.join();
        System.out.println("Forced volatile lost update: " + lostUpdate());
        System.out.println("Atomic update: " + atomicUpdate());
        var account = new Account(100);
        System.out.println("Withdraw 70: " + account.withdraw(70));
        System.out.println("Withdraw 50: " + account.withdraw(50) + "; balance: " + account.balance());
        var source = new ArrayList<>(List.of("reading"));
        var person = new Person("Alex", source);
        source.add("cycling");
        System.out.println("Immutable snapshot: " + person.hobbies());
        System.out.println("Join publishes: " + joinPublishes());
        System.out.println("Cooperative cancellation: " + cooperativeCancel());
        System.out.println("Composed results: " + composeAndCollect());
        System.out.println("Virtual thread results: " + virtualThreads());
    }
}
