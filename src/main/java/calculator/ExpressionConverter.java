package calculator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ExpressionConverter {

    private final StackInterface<String> stack;

    public ExpressionConverter(StackInterface<String> stack) {
        if (stack == null) {
            throw new IllegalArgumentException("Stack cannot be null.");
        }
        this.stack = stack;
        clearStack();
    }

    public String infixToPostfix(String expression) {
        List<String> tokens = tokenize(expression);
        List<String> output = new ArrayList<>();

        clearStack();

        try {
            for (String token : tokens) {
                if (isOperand(token)) {
                    output.add(token);
                } else if ("(".equals(token)) {
                    stack.push(token);
                } else if (")".equals(token)) {
                    while (!stack.isEmpty() && !"(".equals(stack.peek())) {
                        output.add(stack.pop());
                    }

                    if (stack.isEmpty()) {
                        throw new IllegalArgumentException(
                                "Unbalanced parentheses: missing '('.");
                    }
                    stack.pop();
                } else if (isOperator(token)) {
                    while (!stack.isEmpty()
                            && isOperator(stack.peek())
                            && precedence(stack.peek()) >= precedence(token)) {
                        output.add(stack.pop());
                    }
                    stack.push(token);
                }
            }

            while (!stack.isEmpty()) {
                String top = stack.pop();
                if ("(".equals(top)) {
                    throw new IllegalArgumentException(
                            "Unbalanced parentheses: missing ')'.");
                }
                output.add(top);
            }

            return String.join(" ", output);
        } finally {
            clearStack();
        }
    }

    public String infixToPrefix(String expression) {
        List<String> tokens = tokenize(expression);
        Collections.reverse(tokens);
        for (int i = 0; i < tokens.size(); i++) {
            if ("(".equals(tokens.get(i))) {
                tokens.set(i, ")");
            } else if (")".equals(tokens.get(i))) {
                tokens.set(i, "(");
            }
        }

        List<String> output = new ArrayList<>();
        clearStack();

        try {
            for (String token : tokens) {
                if (isOperand(token)) {
                    output.add(token);
                } else if ("(".equals(token)) {
                    stack.push(token);
                } else if (")".equals(token)) {
                    while (!stack.isEmpty() && !"(".equals(stack.peek())) {
                        output.add(stack.pop());
                    }

                    if (stack.isEmpty()) {
                        throw new IllegalArgumentException(
                                "Unbalanced parentheses.");
                    }
                    stack.pop();
                } else if (isOperator(token)) {
                    while (!stack.isEmpty()
                            && isOperator(stack.peek())
                            && precedence(stack.peek()) > precedence(token)) {
                        output.add(stack.pop());
                    }
                    stack.push(token);
                }
            }

            while (!stack.isEmpty()) {
                String top = stack.pop();
                if ("(".equals(top)) {
                    throw new IllegalArgumentException(
                            "Unbalanced parentheses.");
                }
                output.add(top);
            }

            Collections.reverse(output);
            return String.join(" ", output);
        } finally {
            clearStack();
        }
    }

    private int precedence(String operator) {
        switch (operator) {
            case "*":
            case "/":
                return 2;
            case "+":
            case "-":
                return 1;
            default:
                return 0;
        }
    }

    private boolean isOperator(String token) {
        return "+".equals(token) || "-".equals(token)
                || "*".equals(token) || "/".equals(token);
    }

    private boolean isOperand(String token) {
        return !isOperator(token)
                && !"(".equals(token)
                && !")".equals(token);
    }

    private List<String> tokenize(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            throw new IllegalArgumentException("Expression cannot be empty.");
        }

        List<String> tokens = new ArrayList<>();
        int i = 0;

        while (i < expression.length()) {
            char current = expression.charAt(i);

            if (Character.isWhitespace(current)) {
                i++;
            } else if (Character.isLetterOrDigit(current)
                    || current == '_' || current == '.') {
                StringBuilder token = new StringBuilder();

                while (i < expression.length()) {
                    char ch = expression.charAt(i);
                    if (Character.isLetterOrDigit(ch)
                            || ch == '_' || ch == '.') {
                        token.append(ch);
                        i++;
                    } else {
                        break;
                    }
                }
                tokens.add(token.toString());
            } else if ("+-*/()".indexOf(current) >= 0) {
                tokens.add(String.valueOf(current));
                i++;
            } else {
                throw new IllegalArgumentException(
                        "Invalid character: " + current);
            }
        }

        if (tokens.isEmpty()) {
            throw new IllegalArgumentException("Expression cannot be empty.");
        }

        return tokens;
    }

    private void clearStack() {
        while (!stack.isEmpty()) {
            stack.pop();
        }
    }
}
