package interest;

import java.util.Scanner;

public class CompoundInterest {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        try {
            System.out.println("1 — рассчитать итоговую сумму, 2 — рассчитать ставку");
            int mode = Integer.parseInt(readLine(scanner));
            if (mode != 1 && mode != 2) {
                throw new IllegalArgumentException("Выберите 1 или 2.");
            }

            System.out.println("Начальная сумма:");
            double initial = readNumber(scanner);
            System.out.println(mode == 1 ? "Ставка за период, %:" : "Итоговая сумма:");
            double value = readNumber(scanner);
            System.out.println("Количество периодов:");
            int periods = Integer.parseInt(readLine(scanner));

            double result = mode == 1
                    ? futureAmount(initial, value, periods)
                    : requiredRate(initial, value, periods);
            if (!Double.isFinite(result)) {
                throw new IllegalArgumentException("Результат выходит за диапазон чисел.");
            }
            System.out.printf(mode == 1 ? "Итоговая сумма: %.2f%n" : "Ставка за период: %.4f%%%n", result);
        } catch (NumberFormatException ex) {
            System.out.println("Введите число. Количество периодов должно быть целым.");
        } catch (IllegalArgumentException ex) {
            System.out.println(ex.getMessage());
        }
    }

    static double futureAmount(double initial, double rate, int periods) {
        if (initial <= 0 || rate < -100 || periods < 0) {
            throw new IllegalArgumentException("Введите положительную сумму, ставку от -100% и число периодов от 0.");
        }
        return initial * Math.pow(1 + rate / 100, periods);
    }

    static double requiredRate(double initial, double target, int periods) {
        if (initial <= 0 || target < 0 || periods <= 0) {
            throw new IllegalArgumentException("Начальная сумма и число периодов должны быть больше нуля, итоговая сумма — от нуля.");
        }
        return (Math.pow(target / initial, 1.0 / periods) - 1) * 100;
    }

    private static String readLine(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            throw new IllegalArgumentException("Ввод завершился до получения всех данных.");
        }
        return scanner.nextLine().trim();
    }

    private static double readNumber(Scanner scanner) {
        double value = Double.parseDouble(readLine(scanner).replace(',', '.'));
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Введите конечное число.");
        }
        return value;
    }
}
