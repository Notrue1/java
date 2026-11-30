package calculator;

final class Arithmetic {
    private Arithmetic() {
    }

    static double parseNumber(String text) {
        double value = Double.parseDouble(text.trim().replace(',', '.'));
        if (!Double.isFinite(value)) {
            throw new NumberFormatException("Введите конечное число.");
        }
        return value;
    }

    static double calculate(double left, char operator, double right) {
        double result = switch (operator) {
            case '+' -> left + right;
            case '-' -> left - right;
            case '*' -> left * right;
            case '/' -> {
                if (right == 0) {
                    throw new ArithmeticException("Делить на ноль нельзя.");
                }
                yield left / right;
            }
            default -> throw new IllegalArgumentException("Неизвестная операция.");
        };
        if (!Double.isFinite(result)) {
            throw new ArithmeticException("Результат выходит за диапазон чисел.");
        }
        return result;
    }
}
