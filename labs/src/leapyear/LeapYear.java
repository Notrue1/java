package leapyear;

import java.util.Scanner;

public class LeapYear {
    public static boolean isLeap(int year) {
        if (year < 1) {
            throw new IllegalArgumentException("Год должен быть положительным.");
        }
        return year % 400 == 0 || (year % 4 == 0 && year % 100 != 0);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Введите год:");
        try {
            if (!scanner.hasNextLine()) {
                throw new IllegalArgumentException("Год не указан.");
            }
            int year = Integer.parseInt(scanner.nextLine().trim());
            System.out.println(year + (isLeap(year) ? " — високосный год." : " — обычный год."));
        } catch (NumberFormatException ex) {
            System.out.println("Введите целое число в диапазоне от 1 до " + Integer.MAX_VALUE + ".");
        } catch (IllegalArgumentException ex) {
            System.out.println(ex.getMessage());
        }
    }
}
