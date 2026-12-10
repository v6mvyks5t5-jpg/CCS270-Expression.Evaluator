package calculator;

// PART 4 - Sarah Aljaser

import java.util.ArrayList;

public class ExpressionEvaluator {

    private final ExpressionValidator validator = new ExpressionValidator();

    // Breaks a string into tokens using spaces (example: "3 4 + 2 *" -> ["3", "4", "+", "2", "*"])
    private ArrayList<String> getTokens(String expression) {
        ArrayList<String> tokens = new ArrayList<>();
        StringBuilder currentToken = new StringBuilder();

        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);

            // Save token when hitting whitespace
            if (Character.isWhitespace(c)) {
                if (currentToken.length() != 0) {
                    tokens.add(currentToken.toString());
                    currentToken.setLength(0);
                }
            } else {
                currentToken.append(c);
            }
        }

        // Save the last token if there was no trailing space
        if (currentToken.length() != 0) {
            tokens.add(currentToken.toString());
        }

        return tokens;
    }

    // ------------------------------------------------------------------------------------------------------- //

    // Evaluates a postfix expression using whichever stack is passed (ArrayStack or LinkedStack)
    public double evaluatePostfix(String postfixExpr, StackInterface<Double> stack) {
        return runPostfix(postfixExpr, stack, false, null);
    }

    // Same as evaluatePostfix, but also records step-by-step trace lines in an ArrayList
    public ArrayList<String> evaluatePostfixWithTrace(String postfixExpr, StackInterface<Double> stack) {
        ArrayList<String> steps = new ArrayList<>();
        double result = runPostfix(postfixExpr, stack, true, steps);
        steps.add("Result = " + result);
        return steps;
    }

    // ------------------------------------------------------------------------------------------------------- //

    // Evaluates a prefix expression using whichever stack is passed (ArrayStack or LinkedStack)
    public double evaluatePrefix(String prefixExpr, StackInterface<Double> stack) {
        return runPrefix(prefixExpr, stack, false, null);
    }

    // Same as evaluatePrefix, but also records step-by-step trace lines in an ArrayList
    public ArrayList<String> evaluatePrefixWithTrace(String prefixExpr, StackInterface<Double> stack) {
        ArrayList<String> steps = new ArrayList<>();
        double result = runPrefix(prefixExpr, stack, true, steps);
        steps.add("Result = " + result);
        return steps;
    }

    // ------------------------------------------------------------------------------------------------------- //

    // Core postfix evaluation loop (scans tokens from left to right)
    private double runPostfix(String postfixExpr, StackInterface<Double> stack, boolean trace, ArrayList<String> steps) {
        ExpressionValidator.ValidationResult check = validator.validatePostfix(postfixExpr);
        if (!check.valid) {
            throw new IllegalArgumentException(check.message);
        }

        clearStack(stack);
        ArrayList<String> tokens = getTokens(postfixExpr);

        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);

            if (isOperator(token)) {
                // Pop right operand (b) first, then left operand (a) -> a op b
                double b = stack.pop();
                double a = stack.pop();
                double value = calculate(a, b, token.charAt(0));
                stack.push(value);

                if (trace) {
                    steps.add("Op '" + token + "': " + a + " " + token + " " + b + " = " + value + " (pushed)");
                }
            } else {
                double num = Double.parseDouble(token);
                stack.push(num);

                if (trace) {
                    steps.add("Push number " + num);
                }
            }
        }

        return stack.pop();
    }

    // ------------------------------------------------------------------------------------------------------- //

    // Core prefix evaluation loop (scans tokens from right to left)
    private double runPrefix(String prefixExpr, StackInterface<Double> stack, boolean trace, ArrayList<String> steps) {
        ExpressionValidator.ValidationResult check = validator.validatePrefix(prefixExpr);
        if (!check.valid) {
            throw new IllegalArgumentException(check.message);
        }

        clearStack(stack);
        ArrayList<String> tokens = getTokens(prefixExpr);

        for (int i = tokens.size() - 1; i >= 0; i--) {
            String token = tokens.get(i);

            if (isOperator(token)) {
                // Scanning right-to-left: first pop is left operand (a), second pop is right operand (b)
                double a = stack.pop();
                double b = stack.pop();
                double value = calculate(a, b, token.charAt(0));
                stack.push(value);

                if (trace) {
                    steps.add("Op '" + token + "': " + a + " " + token + " " + b + " = " + value + " (pushed)");
                }
            } else {
                double num = Double.parseDouble(token);
                stack.push(num);

                if (trace) {
                    steps.add("Push number " + num);
                }
            }
        }

        return stack.pop();
    }

    // ------------------------------------------------------------------------------------------------------- //

    // Performs basic math for a single operator
    private double calculate(double a, double b, char op) {
        switch (op) {
            case '+':
                return a + b;
            case '-':
                return a - b;
            case '*':
                return a * b;
            case '/':
                if (b == 0) {
                    throw new ArithmeticException("Cannot divide by zero.");
                }
                return a / b;
            case '^':
                return Math.pow(a, b);
            default:
                throw new IllegalArgumentException("Unknown operator: " + op);
        }
    }

    // Checks if a token is a single-character math operator
    private boolean isOperator(String token) {
        if (token.length() != 1) {
            return false;
        }
        char c = token.charAt(0);
        return c == '+' || c == '-' || c == '*' || c == '/';
    }

    // Removes any leftover items from the stack before starting a new evaluation
    private void clearStack(StackInterface<Double> stack) {
        while (!stack.isEmpty()) {
            stack.pop();
        }
    }
}