
import java.util.*;

public class Main {

    // Operator precedence
    static int prec(String op) {
        switch (op) {
            case "*":
            case "/": return 2;
            case "+":
            case "-": return 1;
            default: return -1;
        }
    }


    // Check if token is operator
    static boolean isOperator(String t) {
        return t.equals("+") || t.equals("-") || t.equals("*") || t.equals("/");
    }

    // Tokenize: integers, operators, parentheses, and unary minus
    static List<String> tokenize(String s) {
        List<String> tokens = new ArrayList<>();
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);

            // Skip whitespace
            if (Character.isWhitespace(c)) { i++; continue; }

            // Number (multi-digit)
            if (Character.isDigit(c)) {
                int j = i;
                while (j < s.length() && Character.isDigit(s.charAt(j))) j++;
                tokens.add(s.substring(i, j)); // whole integer
                i = j;
                continue;
            }

            // Parentheses
            if (c == '(' || c == ')') {
                tokens.add(String.valueOf(c));
                i++;
                continue;
            }

            // Operators: + - * /
            if (c == '+' || c == '*' || c == '/' || c == '-') {
                tokens.add(String.valueOf(c));
                i++;
                continue;
            }

            throw new IllegalArgumentException("Unexpected character: '" + c + "' at position " + i);
        }
        return tokens;
    }

    // Convert infix tokens to postfix tokens using Shunting Yard
    public static List<String> infixToPostfixTokens(String infix) {
        List<String> tokens = tokenize(infix);
        List<String> output = new ArrayList<>();
        Stack<String> ops = new Stack<>();

        for (String t : tokens) {
            if (isInteger(t)) {
                output.add(t);
            }
            else if (t.equals("(")) {
                ops.push(t);
            }
            else if (t.equals(")")) {
                while (!ops.isEmpty() && !ops.peek().equals("(")) {
                    output.add(ops.pop());
                }
                if (ops.isEmpty() || !ops.peek().equals("(")) {
                    throw new IllegalArgumentException("Mismatched parentheses");
                }
                ops.pop(); // remove '('
            }
            else if (isOperator(t)) {
                while (!ops.isEmpty() && !ops.peek().equals("(") &&
                        (prec(ops.peek()) > prec(t) ||
                                (prec(ops.peek()) == prec(t)))) {
                    output.add(ops.pop());
                }
                ops.push(t);
            }
            else {
                throw new IllegalArgumentException("Unexpected token: " + t);
            }
        }

        while (!ops.isEmpty()) {
            String op = ops.pop();
            if (op.equals("(") || op.equals(")"))
                throw new IllegalArgumentException("Mismatched parentheses at end");
            output.add(op);
        }
        return output;
    }

    // Evaluate a postfix token list
    public static long evalPostfix(List<String> postfix) {
            Stack<Long> st = new Stack<>();
        for (String t : postfix) {
            if (isInteger(t)) {
                st.push(Long.parseLong(t));
            } else if (isOperator(t)) {
                if (st.size() < 2) throw new IllegalArgumentException("Insufficient operands for " + t);
                long b = st.pop();
                long a = st.pop();
                long r;
                switch (t) {
                    case "+": r = a + b; break;
                    case "-": r = a - b; break;
                    case "*": r = a * b; break;
                    case "/":
                        if (b == 0) throw new ArithmeticException("Division by zero");
                        r = a / b; // integer division
                        break;
                    default: throw new IllegalStateException("Unknown operator " + t);
                }
                st.push(r);
            } else {
                throw new IllegalArgumentException("Unexpected token in postfix: " + t);
            }
        }
        if (st.size() != 1) throw new IllegalStateException("Invalid postfix expression");
        return st.pop();
    }

    // Helpers
    static boolean isInteger(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!Character.isDigit(c)) return false;
        }
        return true;
    }


    public static void main(String[] args) {
//        String exp = "(11 + 18) * 20 - 2";
//
//        List<String> postfix = infixToPostfixTokens(exp);
//        System.out.println("Postfix: " + String.join(" ", postfix));
//
//        long value = evalPostfix(postfix);
//        System.out.println("Value: " + value);

        System.out.println("Please enter the infix expression you want to evaluate:");
        Scanner scanner = new Scanner(System.in);
        String inputExpression = scanner.nextLine();
        List<String> postfix = infixToPostfixTokens(inputExpression);
        System.out.println("Postfix: " + String.join(" ", postfix));

        long value = evalPostfix(postfix);
        System.out.println("Value: " + value);
    }
}
