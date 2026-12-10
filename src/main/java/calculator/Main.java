package calculator;
import java.util.Scanner;
public class Main {
    static <T> StackInterface<T> stack(boolean linked) { return linked ? new LinkedStack<>() : new ArrayStack<>(); }
    static double run(String notation, String expr, boolean linked, boolean trace) {
        ExpressionValidator v = new ExpressionValidator();
        ExpressionEvaluator e = new ExpressionEvaluator();
        if (notation.equals("1")) {
            var check = v.validateInfix(expr);
            if (!check.valid) throw new IllegalArgumentException(check.message);
            ExpressionConverter c = new ExpressionConverter(stack(linked));
            String post = c.infixToPostfix(expr), pre = c.infixToPrefix(expr);
            if (trace) { System.out.println("Postfix: " + post); System.out.println("Prefix: " + pre); }
            expr = post; notation = "2";
        }
        if (!notation.equals("2") && !notation.equals("3")) throw new IllegalArgumentException("Unknown notation");
        double result = notation.equals("2") ? e.evaluatePostfix(expr, stack(linked)) : e.evaluatePrefix(expr, stack(linked));
        if (trace) (notation.equals("2") ? e.evaluatePostfixWithTrace(expr, stack(linked)) : e.evaluatePrefixWithTrace(expr, stack(linked))).forEach(System.out::println);
        return result;
    }
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("benchmark")) { PerformanceTest.main(args); return; }
        if (args.length > 0 && args[0].equals("test")) { CorrectnessTest.main(args); return; }
        Scanner in = new Scanner(System.in);
        System.out.println("Stack: 1 Array / 2 Linked");
        boolean linked = in.nextLine().trim().equals("2");
        System.out.println("Notation: 1 Infix / 2 Postfix / 3 Prefix");
        String notation = in.nextLine().trim();
        System.out.println("Enter expression:");
        try { run(notation, in.nextLine(), linked, true); }
        catch (RuntimeException ex) { System.out.println("Error: " + ex.getMessage()); }
    }
}
