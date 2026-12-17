import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/** Historical Java 21–23 preview API: compile/run with matching preview flags. */
public class StructuredConcurrencyPreview {
    record Meal(String burger, String soup, String salad) {}

    // BEGIN scope_success
    static Meal prepareMeal() throws InterruptedException, ExecutionException {
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            var burger = scope.fork(() -> "Burger");
            var soup = scope.fork(() -> "Soup");
            var salad = scope.fork(() -> "Salad");
            scope.join();
            scope.throwIfFailed();
            return new Meal(burger.get(), soup.get(), salad.get());
        }
    }
    // END scope_success

    // BEGIN scope_failure
    static void failTogether() throws InterruptedException, ExecutionException {
        CountDownLatch started = new CountDownLatch(1);
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            scope.fork(() -> {
                started.countDown();
                try {
                    Thread.sleep(30_000);
                } catch (InterruptedException e) {
                    System.out.println("Sibling interrupted");
                    throw e;
                }
                return "Burger";
            });
            scope.fork(() -> {
                if (!started.await(5, TimeUnit.SECONDS))
                    throw new IllegalStateException("Sibling did not start");
                throw new IllegalStateException("Soup failed");
            });
            scope.join();
            scope.throwIfFailed();
        }
    }
    // END scope_failure

    public static void main(String[] args) throws Exception {
        Meal meal = prepareMeal();
        if (!meal.equals(new Meal("Burger", "Soup", "Salad")))
            throw new AssertionError("Meal result mismatch");
        System.out.println(meal);
        try {
            failTogether();
            throw new AssertionError("Expected scope failure");
        } catch (ExecutionException expected) {
            if (!"Soup failed".equals(expected.getCause().getMessage()))
                throw new AssertionError(expected);
            System.out.println("Scope failure was propagated to the owner.");
        }
    }
}
