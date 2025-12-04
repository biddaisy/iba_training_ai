package struct.concurr.demo;

import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.StructuredTaskScope;

/**
 * Evaluates a list of rules concurrently using structured concurrency
 * - Each rule runs in its own virtual thread.
 * - If any rule returns "REJECTED", all others are cancelled immediately.
 * - If all accept, result = "ACCEPTED".
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
public class Evaluator {

    private final List<EvaluationRule> rules;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public Evaluator(List<EvaluationRule> rules) {
        this.rules = rules;
    }

    public String evaluate(String input) {
        log("Starting evaluation for input: '%s'", input);

        Duration timeout = Duration.ofSeconds(5);

        try (var scope = StructuredTaskScope.open(
                /* joiner */ StructuredTaskScope.Joiner.allUntil(subtask -> subtask.get().equals("REJECTED")),
                /* configFn */ cf -> cf.withTimeout(timeout)
        )) {
            for (EvaluationRule rule : rules) {
                scope.fork(() -> runRule(rule, input));
            }

            var tasksStream = scope.join(); // this is blocking method call

            tasksStream.toList().forEach(task -> log("Task: '%s'", task));

            var scopeCancelled = scope.isCancelled();

            var result = scopeCancelled ? "REJECTED" : "ACCEPTED";

            log("Global result for '%s' = %s", input, result);

            return result;

        } catch (StructuredTaskScope.TimeoutException e) {
            throw new RuntimeException("Evaluation timed out", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    private String runRule(EvaluationRule rule, String input) throws InterruptedException {
        String thread = Thread.currentThread().toString();

        log("[%s] Rule '%s' START (preDelay=%d, postDelay=%d)", thread, rule.name(), rule.preDelayMs(), rule.postDelayMs());
        Thread.sleep(rule.preDelayMs());

        log("[%s] Rule '%s' evaluating...", thread, rule.name());
        boolean rejected = rule.condition().test(input);
        Thread.sleep(rule.postDelayMs());
        log("[%s] Rule '%s' evaluated ...", thread, rule.name());

        if (Thread.currentThread().isInterrupted()) {
            log("[%s] Rule '%s' CANCELLED", thread, rule.name());
            return null;
        }

        if (rejected) {
            log("[%s] Rule '%s' REJECTED", thread, rule.name());
            return "REJECTED";
        } else {
            log("[%s] Rule '%s' ACCEPTED", thread, rule.name());
            return "ACCEPTED";
        }
    }

    /**
     * Utility logging method, make a note -- it's synchronized, so no race outputs in console
     */
    public static synchronized void log(String fmt, Object... args) {
        String msg = String.format(fmt, args);
        String finalMsg = String.format("[%s] %s%n", LocalTime.now().format(TIME_FMT), msg);
        System.out.print(finalMsg);
    }
}
