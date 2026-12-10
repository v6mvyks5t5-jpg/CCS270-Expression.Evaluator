package calculator;

// PART 4 - Sarah Aljaser

import java.util.ArrayList;

public class ExpressionValidator {

    // Simple helper object to return whether an expression is valid + an error/status message
    public static class ValidationResult {
        public final boolean valid;
        public final String message;

        public ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }
    }

    // Helper method: breaks a string into separate tokens using spaces (like "3 4 + 2 *" -> ["3", "4", "+", "2", "*"])
    private ArrayList<String> getTokens(String expression) {
        ArrayList<String> tokens = new ArrayList<>();
        StringBuilder currentToken = new StringBuilder();

        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);

            // If we hit a space, save the current token (if we have one) and reset it
            if (Character.isWhitespace(c)) {
                if (currentToken.length() != 0) {
                    tokens.add(currentToken.toString());
                    currentToken.setLength(0);
                }
            } else {
                // Keep adding characters to the current token until we hit a space
                currentToken.append(c);
            }
        }

        // Save the last token if the expression didn't end with a space
        if (currentToken.length() != 0) {
            tokens.add(currentToken.toString());
        }

        return tokens;
    }

    // ------------------------------------------------------------------------------------------------------- //

    // Checks basic syntax for an infix expression (for example: "(2 + 3) * 4")
    public ValidationResult validateInfix(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            return new ValidationResult(false, "Expression is empty.");
        }

        String s = expression.trim();
        int openParens = 0; // Keeps track of unclosed parentheses
        boolean expectOperand = true; // True when the next thing must be a number, "(", or +/-; false when an operator or ")" is allowed next

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);

            // Skips spaces
            if (Character.isWhitespace(c)) {
                continue;
            }

            // Handles numbers (including multi-digit and decimals)
            if (Character.isDigit(c) || c == '.') {
                if (!expectOperand) {
                    return new ValidationResult(false, "Missing operator before number '" + c + "'.");
                }
                // Move through the rest of the number
                while (i + 1 < s.length() && (Character.isDigit(s.charAt(i + 1)) || s.charAt(i + 1) == '.')) {
                    i++;
                }
                expectOperand = false;
            }

            // Opening parenthesis
            else if (c == '(') {
                if (!expectOperand) {
                    return new ValidationResult(false, "Missing operator before '('.");
                }
                openParens++;
                expectOperand = true;
            }

            // Closing parenthesis
            else if (c == ')') {
                if (expectOperand) {
                    return new ValidationResult(false, "Unexpected ')' or missing operand before ')'.");
                }
                openParens--;
                if (openParens < 0) {
                    return new ValidationResult(false, "Unmatched closing parenthesis ')'.");
                }
                expectOperand = false;
            }

            // Operators (+, -, *, /, ^)
            else if (isOperator(c)) {
                // Allow '-' or '+' at the very start or right after '(' for negative/positive numbers
                boolean canBeUnary = false;
                if (!canBeUnary && expectOperand) {
                    return new ValidationResult(false, "Missing operator before operator '" + c + "'.");
                }
                expectOperand = true;
            }

            // Any other character is invalid
            else {
                return new ValidationResult(false, "Invalid character '" + c + "'.");
            }
        }

        if (openParens != 0) {
            return new ValidationResult(false, "Unbalanced parentheses.");
        }
        if (expectOperand) {
            return new ValidationResult(false, "Expression ends with an operator or '('.");
        }

        return new ValidationResult(true, "Valid infix expression.");
    }

    // ------------------------------------------------------------------------------------------------------- //

    // Checks a space-separated postfix expression (example: "3 4 + 2 *") using a token list
    public ValidationResult validatePostfix(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            return new ValidationResult(false, "Postfix expression is empty.");
        }

        ArrayList<String> tokens = getTokens(expression);
        int operandsOnStack = 0;

        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);

            if (isNumber(token)) {
                operandsOnStack++; // Pushing a number adds 1 item to the stack
            } else if (token.length() == 1 && isOperator(token.charAt(0))) {
                // Binary operators need at least 2 operands; they pop 2 and push 1 (-1 net)
                if (operandsOnStack < 2) {
                    return new ValidationResult(false, "Not enough operands for '" + token + "'.");
                }
                operandsOnStack--;
            } else {
                return new ValidationResult(false, "Invalid token '" + token + "'.");
            }
        }

        // A valid postfix expression ends with exactly 1 final result on the stack
        if (operandsOnStack != 1) {
            return new ValidationResult(false, "Invalid postfix expression.");
        }

        return new ValidationResult(true, "Valid postfix expression.");
    }

    // ------------------------------------------------------------------------------------------------------- //

    // Checks a space-separated prefix expression (example: "* + 3 4 2") by scanning tokens right-to-left
    public ValidationResult validatePrefix(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            return new ValidationResult(false, "Prefix expression is empty.");
        }

        ArrayList<String> tokens = getTokens(expression);
        int operandsOnStack = 0;

        // Prefix evaluation reads from the last token back to the first token
        for (int i = tokens.size() - 1; i >= 0; i--) {
            String token = tokens.get(i);

            if (isNumber(token)) {
                operandsOnStack++; // Pushing a number adds 1 item to the stack
            } else if (token.length() == 1 && isOperator(token.charAt(0))) {
                // Binary operators need at least 2 operands; they pop 2 and push 1 (-1 net)
                if (operandsOnStack < 2) {
                    return new ValidationResult(false, "Not enough operands for '" + token + "'.");
                }
                operandsOnStack--;
            } else {
                return new ValidationResult(false, "Invalid token '" + token + "'.");
            }
        }

        // A valid prefix expression ends with exactly 1 final result on the stack
        if (operandsOnStack != 1) {
            return new ValidationResult(false, "Invalid prefix expression.");
        }

        return new ValidationResult(true, "Valid prefix expression.");
    }

    // ------------------------------------------------------------------------------------------------------- //

    // Returns true if char c is a supported math operator
    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }

    // Returns true if a string token can be parsed as a number
    private boolean isNumber(String token) {
        try {
            Double.parseDouble(token);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
