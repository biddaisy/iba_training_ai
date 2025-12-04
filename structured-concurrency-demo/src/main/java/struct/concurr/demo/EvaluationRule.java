package struct.concurr.demo;

import java.util.function.Predicate;

/**
 * Simple record representing an evaluation rule.
 * @param preDelayMs delay before running the predicate (ms)
 * @param postDelayMs delay after running the predicate (ms)
 * @param condition the word rejection predicate, i.e. if the predicate returns <code>true</code> then the word must be rejected immediately
 * @param name readable representation of the rule name for logging purposes
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
public record EvaluationRule(int preDelayMs, int postDelayMs, Predicate<String> condition, String name) {
}