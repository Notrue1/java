package calculator;

import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ConsoleCalculator {
    private static final String NUMBER = "[+-]?(?:\\d+(?:[.,]\\d*)?|[.,]\\d+)";
    private static final Pattern EXPRESSION = Pattern.compile(
            "(" + NUMBER + ")\\s*([+*/-])\\s*(" + NUMBER + ")");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Введите выражение, например 2 * 6.5");
        if (!scanner.hasNextLine()) {
            return;
        }
        Matcher expression = EXPRESSION.matcher(scanner.nextLine().trim());
        if (!expression.matches()) {
            System.out.println("Введите два числа и одно действие: +, -, * или /.");
            return;
        }
        try {
            double left = Arithmetic.parseNumber(expression.group(1));
            double right = Arithmetic.parseNumber(expression.group(3));
            System.out.println(Arithmetic.calculate(left, expression.group(2).charAt(0), right));
        } catch (IllegalArgumentException | ArithmeticException ex) {
            System.out.println("Ошибка: " + ex.getMessage());
        }
    }
}
