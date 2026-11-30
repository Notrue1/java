package layouts;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class LayoutDemo extends JFrame {
    public LayoutDemo() {
        super("BorderLayout и FlowLayout");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(6, 6));

        JLabel title = new JLabel("Панель кнопок", SwingConstants.CENTER);
        title.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        JLabel status = new JLabel("Сузьте окно, чтобы увидеть перенос кнопок.", SwingConstants.CENTER);
        status.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        for (int i = 1; i <= 6; i++) {
            JButton button = new JButton("Кнопка " + i);
            button.addActionListener(event -> status.setText("Выбрана " + button.getText().toLowerCase()));
            buttons.add(button);
        }

        add(title, BorderLayout.NORTH);
        add(buttons, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        setSize(620, 240);
        setLocationByPlatform(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LayoutDemo().setVisible(true));
    }
}
