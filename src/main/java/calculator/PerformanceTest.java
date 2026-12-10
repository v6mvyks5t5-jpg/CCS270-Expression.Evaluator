package calculator;

// PART 4 - Sarah Aljaser

public class PerformanceTest {

    // Input sizes (number of tokens in generated expressions)
    private static final int[] inputSizes = {99, 499, 999, 4999, 9999};
    private static final int trials = 5;

    public static void main(String[] args) {
        ExpressionEvaluator evaluator = new ExpressionEvaluator();

        // Warm-up run so Java optimizes the code before actual timing starts
        warmUp(evaluator);

        System.out.println("-- Core operation 1: Postfix Evaluation (ns) --");
        runPostfixBenchmark(evaluator);

        System.out.println();
        System.out.println("-- Core operation 2: Prefix Evaluation (ns) --");
        runPrefixBenchmark(evaluator);
    }

    // ------------------------------------------------------------------------------------------------------- //

    // Runs a quick test before timing so the first measured trial isn't artificially slow
    private static void warmUp(ExpressionEvaluator evaluator) {
        String samplePostfix = buildPostfixExpression(200);
        String samplePrefix = buildPrefixExpression(200);

        for (int i = 0; i < 10; i++) {
            evaluator.evaluatePostfix(samplePostfix, new ArrayStack<>());
            evaluator.evaluatePostfix(samplePostfix, new LinkedStack<>());
            evaluator.evaluatePrefix(samplePrefix, new ArrayStack<>());
            evaluator.evaluatePrefix(samplePrefix, new LinkedStack<>());
        }
    }

    // ------------------------------------------------------------------------------------------------------- //

    // Benchmarks postfix evaluation for both ArrayStack and LinkedStack across all sizes
    private static void runPostfixBenchmark(ExpressionEvaluator evaluator) {
        System.out.println("Stack        | Size (n) | Trial 1 | Trial 2 | Trial 3 | Trial 4 | Trial 5 | Mean (ns)");

        for (int i = 0; i < inputSizes.length; i++) {
            int n = inputSizes[i];
            // Build the test expression outside the timer so generation time is not counted
            String postfixExpr = buildPostfixExpression(n);

            timePostfix("ArrayStack", n, postfixExpr, evaluator);
            timePostfix("LinkedStack", n, postfixExpr, evaluator);
        }
    }

    // ------------------------------------------------------------------------------------------------------- //

    // Benchmarks prefix evaluation for both ArrayStack and LinkedStack across all sizes
    private static void runPrefixBenchmark(ExpressionEvaluator evaluator) {
        System.out.println("Stack        | Size (n) | Trial 1 | Trial 2 | Trial 3 | Trial 4 | Trial 5 | Mean (ns)");

        for (int i = 0; i < inputSizes.length; i++) {
            int n = inputSizes[i];
            // Build the test expression outside the timer so generation time is not counted
            String prefixExpr = buildPrefixExpression(n);

            timePrefix("ArrayStack", n, prefixExpr, evaluator);
            timePrefix("LinkedStack", n, prefixExpr, evaluator);
        }
    }

    // ------------------------------------------------------------------------------------------------------- //

    // Runs postfix evaluation 'trials' times on one stack type and prints each trial + mean
    private static void timePostfix(String label, int n, String expr, ExpressionEvaluator evaluator) {
        long[] times = new long[trials];
        long sum = 0;

        for (int t = 0; t < trials; t++) {
            StackInterface<Double> stack;
            if (label.equals("ArrayStack")) {
                stack = new ArrayStack<>();
            } else {
                stack = new LinkedStack<>();
            }

            long start = System.nanoTime();
            evaluator.evaluatePostfix(expr, stack);
            long end = System.nanoTime();

            long elapsed = end - start;
            times[t] = elapsed;
            sum = sum + elapsed;
        }

        double mean = (double) sum / trials;
        printRow(label, n, times, mean);
    }

    // ------------------------------------------------------------------------------------------------------- //

    // Runs prefix evaluation 'trials' times on one stack type and prints each trial + mean
    private static void timePrefix(String label, int n, String expr, ExpressionEvaluator evaluator) {
        long[] times = new long[trials];
        long sum = 0;

        for (int t = 0; t < trials; t++) {
            StackInterface<Double> stack;
            if (label.equals("ArrayStack")) {
                stack = new ArrayStack<>();
            } else {
                stack = new LinkedStack<>();
            }

            long start = System.nanoTime();
            evaluator.evaluatePrefix(expr, stack);
            long end = System.nanoTime();

            long elapsed = end - start;
            times[t] = elapsed;
            sum = sum + elapsed;
        }

        double mean = (double) sum / trials;
        printRow(label, n, times, mean);
    }

    // ------------------------------------------------------------------------------------------------------- //

    // Prints one line of results: stack name, size, all 5 trials, and the average
    private static void printRow(String label, int n, long[] times, double mean) {
        System.out.println(
                label + " | " + n + " | " +
                        times[0] + " | " + times[1] + " | " + times[2] + " | " + times[3] + " | " + times[4] + " | " +
                        mean
        );
    }

    // ------------------------------------------------------------------------------------------------------- //

    // Creates a valid postfix expression with roughly 'targetTokens' tokens (like "2 1 + 1 - 1 + ...")
    private static String buildPostfixExpression(int targetTokens) {
        if (targetTokens < 3) {
            return "2 1 +";
        }

        String expr = "2 1 +";
        int tokenCount = 3;
        boolean usePlus = true;

        while (tokenCount + 2 <= targetTokens) {
            if (usePlus) {
                expr = expr + " 1 +";
            } else {
                expr = expr + " 1 -";
            }
            usePlus = !usePlus;
            tokenCount = tokenCount + 2;
        }

        return expr;
    }

    // ------------------------------------------------------------------------------------------------------- //

    // Creates a valid prefix expression with roughly 'targetTokens' tokens (like "+ - + 2 1 1 1 ...")
    private static String buildPrefixExpression(int targetTokens) {
        if (targetTokens < 3) {
            return "+ 2 1";
        }

        int pairs = (targetTokens - 3) / 2;
        String prefixOps = "";
        String trailingOnes = "";

        for (int i = 0; i < pairs; i++) {
            if (i % 2 == 0) {
                prefixOps = prefixOps + "+ ";
            } else {
                prefixOps = prefixOps + "- ";
            }
            trailingOnes = trailingOnes + " 1";
        }

        return prefixOps + "+ 2 1" + trailingOnes;
    }
}