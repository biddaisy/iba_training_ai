package struct.concurr.demo;

import java.util.List;

/**
 * Demonstration class for concurrent evaluation of multiple text-based rules
 * using the {@link Evaluator} and structured concurrency.
 *
 * @see Evaluator
 * @see EvaluationRule
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
public class Main {

    public static void main(String[] args) {
        var rules = List.of(
                new EvaluationRule(400, 600, s -> s.length() < 3, "Length < 3"),
                new EvaluationRule(300, 400, s -> !s.contains("a"), "Does not contain 'a'"),
                new EvaluationRule(550, 150, s -> !Character.isLowerCase(s.charAt(0)), "Start with uppercase"),
                new EvaluationRule(350, 200, s -> s.endsWith("!"), "Ending with '!'")
        );

        var evaluator = new Evaluator(rules);

        measureTest("TEST 1", () -> evaluator.evaluate("cat"));
        measureTest("TEST 2", () -> evaluator.evaluate("c!"));
        measureTest("TEST 3", () -> evaluator.evaluate("Dog"));
    }

    private static void measureTest(String testName, Runnable test) {
        System.out.println("\n--- " + testName + " ---");
        long startTime = System.nanoTime();
        test.run();
        long endTime = System.nanoTime();
        double duration = (endTime - startTime) / 1_000_000_000.0;
        Evaluator.log("%s completed in: %.3f seconds%n", testName, duration);
    }
}