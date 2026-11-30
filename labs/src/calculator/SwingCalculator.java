package calculator;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class SwingCalculator extends JFrame {
    private final JTextField left = new JTextField(12);
    private final JTextField right = new JTextField(12);
    private final JLabel result = new JLabel("Введите два числа и выберите действие.");

    public SwingCalculator() {
        super("Калькулятор");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel fields = new JPanel(new GridLayout(2, 2, 8, 8));
        JLabel leftLabel = new JLabel("Первое число");
        leftLabel.setLabelFor(left);
        JLabel rightLabel = new JLabel("Второе число");
        rightLabel.setLabelFor(right);
        fields.add(leftLabel);
        fields.add(left);
        fields.add(rightLabel);
        fields.add(right);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (char operator : new char[]{'+', '-', '*', '/'}) {
            JButton button = new JButton(String.valueOf(operator));
            button.addActionListener(event -> showResult(operator));
            actions.add(button);
        }

        content.add(fields, BorderLayout.NORTH);
        content.add(actions, BorderLayout.CENTER);
        content.add(result, BorderLayout.SOUTH);
        setContentPane(content);
        pack();
        setMinimumSize(getSize());
        setLocationByPlatform(true);
    }

    private void showResult(char operator) {
        try {
            double first = Arithmetic.parseNumber(left.getText());
            double second = Arithmetic.parseNumber(right.getText());
            result.setText("Результат: " + Arithmetic.calculate(first, operator, second));
        } catch (NumberFormatException ex) {
            result.setText("Введите два корректных числа.");
        } catch (ArithmeticException ex) {
            result.setText(ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SwingCalculator().setVisible(true));
    }
}
