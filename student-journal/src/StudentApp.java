import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class StudentApp extends JFrame {

    private final StudentService service;
    private final JournalFile journalFile;
    private boolean unsavedChanges;

    // Таблица студентов
    private DefaultTableModel studentTableModel;
    private JTable studentTable;
    private JTextField searchField;

    // Таблица оценок
    private DefaultTableModel gradeTableModel;
    private JTable gradeTable;

    // Статистика
    private JLabel lblTotalStudents;
    private JLabel lblTotalSubjects;
    private JLabel lblOverallAvg;
    private JLabel lblTopStudent;

    // Цвета
    private static final Color PRIMARY = new Color(41, 98, 255);
    private static final Color BG = new Color(245, 247, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(33, 37, 41);
    private static final Color TEXT_SECONDARY = new Color(108, 117, 125);
    private static final Color SUCCESS = new Color(40, 167, 69);
    private static final Color DANGER = new Color(220, 53, 69);

    public StudentApp(StudentService service, JournalFile journalFile) {
        this.service = service;
        this.journalFile = journalFile;

        setTitle("Информационная система учета студентов");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                if (!unsavedChanges || saveJournal()) {
                    dispose();
                } else if (JOptionPane.showConfirmDialog(StudentApp.this,
                        "Закрыть программу без сохранения изменений?", "Выход",
                        JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    dispose();
                }
            }
        });
        setSize(1100, 750);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);

        initUI();
        refreshAll();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 0));

        // Верхняя панель
        add(createHeader(), BorderLayout.NORTH);

        // Центральная часть — вкладки
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tabs.setBackground(BG);
        tabs.addTab("Студенты", createStudentsPanel());
        tabs.addTab("Предметы", createSubjectsPanel());
        tabs.addTab("Оценки", createGradesPanel());
        tabs.addTab("Статистика", createStatsPanel());

        add(tabs, BorderLayout.CENTER);
    }

    // ===== HEADER =====

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JLabel title = new JLabel("Система учета студентов");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        JLabel subtitle = new JLabel("Управление студентами, предметами и оценками");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(new Color(200, 215, 255));
        header.add(subtitle, BorderLayout.EAST);

        return header;
    }

    // ===== ВКЛАДКА: СТУДЕНТЫ =====

    private JPanel createStudentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Верхняя панель — поиск + кнопки
        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setOpaque(false);

        // Поиск
        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setOpaque(false);
        JLabel searchLabel = new JLabel("Поиск: ");
        searchLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchField = new JTextField(20);
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchLabel.setLabelFor(searchField);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                filterStudents();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                filterStudents();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                filterStudents();
            }
        });
        searchPanel.add(searchLabel, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        // Кнопки
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        btnPanel.setOpaque(false);

        JButton btnAdd = createButton("Добавить", SUCCESS);
        btnAdd.addActionListener(e -> showAddStudentDialog());

        JButton btnDelete = createButton("Удалить", DANGER);
        btnDelete.addActionListener(e -> deleteSelectedStudent());

        btnPanel.add(btnAdd);
        btnPanel.add(btnDelete);

        topBar.add(searchPanel, BorderLayout.CENTER);
        topBar.add(btnPanel, BorderLayout.EAST);

        // Таблица
        String[] columns = {"ID", "Фамилия", "Имя", "Группа", "Оценок", "Ср. балл"};
        studentTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = createStyledTable(studentTableModel);
        studentTable.getColumnModel().getColumn(0).setMaxWidth(50);
        studentTable.getColumnModel().getColumn(4).setMaxWidth(80);
        studentTable.getColumnModel().getColumn(5).setMaxWidth(100);

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(222, 226, 230)));

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ===== ВКЛАДКА: ПРЕДМЕТЫ =====

    private JPanel createSubjectsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Список предметов
        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> subjectList = new JList<>(listModel);
        subjectList.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subjectList.setFixedCellHeight(35);
        subjectList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JLabel header = new JLabel();
        header.setFont(new Font("SansSerif", Font.BOLD, 16));
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        Runnable refreshSubjects = () -> {
            listModel.clear();
            for (Subject s : service.getAllSubjects()) {
                listModel.addElement("  " + s.getName());
            }
            header.setText("Список предметов (" + listModel.size() + ")");
        };
        refreshSubjects.run();

        JScrollPane scrollPane = new JScrollPane(subjectList);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(222, 226, 230)));

        // Кнопки
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        btnPanel.setOpaque(false);

        JButton btnAdd = createButton("Добавить предмет", SUCCESS);
        btnAdd.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this,
                    "Введите название предмета:", "Новый предмет",
                    JOptionPane.PLAIN_MESSAGE);
            if (name != null && !name.trim().isEmpty()) {
                Subject subj = service.addSubject(name.trim());
                if (subj == null) {
                    JOptionPane.showMessageDialog(this,
                            "Предмет с таким названием уже существует!",
                            "Ошибка", JOptionPane.WARNING_MESSAGE);
                } else {
                    refreshSubjects.run();
                    journalChanged();
                }
            }
        });

        JButton btnDelete = createButton("Удалить", DANGER);
        btnDelete.addActionListener(e -> {
            int idx = subjectList.getSelectedIndex();
            if (idx >= 0) {
                Subject subj = service.getAllSubjects().get(idx);
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Удалить предмет «" + subj.getName() + "» и все оценки по нему?",
                        "Подтверждение", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    service.removeSubject(subj.getId());
                    refreshSubjects.run();
                    journalChanged();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Выберите предмет для удаления");
            }
        });

        btnPanel.add(btnAdd);
        btnPanel.add(btnDelete);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(header, BorderLayout.WEST);
        topPanel.add(btnPanel, BorderLayout.EAST);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ===== ВКЛАДКА: ОЦЕНКИ =====

    private JPanel createGradesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Кнопка выставить оценку
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topBar.setOpaque(false);

        JButton btnAddGrade = createButton("Выставить оценку", PRIMARY);
        btnAddGrade.addActionListener(e -> showAddGradeDialog());

        topBar.add(btnAddGrade);

        // Таблица оценок
        String[] columns = {"Студент", "Группа", "Предмет", "Оценка", "Дата"};
        gradeTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        gradeTable = createStyledTable(gradeTableModel);
        gradeTable.getColumnModel().getColumn(3).setMaxWidth(80);

        // Кастомный рендер для оценок
        gradeTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);
                setHorizontalAlignment(CENTER);
                if (!isSelected && value != null) {
                    int grade = Integer.parseInt(value.toString());
                    if (grade == 5) setForeground(SUCCESS);
                    else if (grade >= 4) setForeground(new Color(0, 123, 255));
                    else if (grade == 3) setForeground(new Color(255, 165, 0));
                    else setForeground(DANGER);
                    setFont(new Font("SansSerif", Font.BOLD, 14));
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(gradeTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(222, 226, 230)));

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ===== ВКЛАДКА: СТАТИСТИКА =====

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 15, 15));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        lblTotalStudents = new JLabel("0");
        lblTotalSubjects = new JLabel("0");
        lblOverallAvg = new JLabel("0.00");
        lblTopStudent = new JLabel("—");

        panel.add(createStatCard("Всего студентов", lblTotalStudents, PRIMARY));
        panel.add(createStatCard("Предметов", lblTotalSubjects, new Color(111, 66, 193)));
        panel.add(createStatCard("Общий средний балл", lblOverallAvg, SUCCESS));
        panel.add(createStatCard("Лучший студент", lblTopStudent, new Color(255, 152, 0)));

        return panel;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        titleLabel.setForeground(TEXT_SECONDARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        valueLabel.setForeground(accentColor);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        valueLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        card.add(titleLabel);
        card.add(valueLabel);

        return card;
    }

    // ===== ДИАЛОГИ =====

    private void showAddStudentDialog() {
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField firstNameField = new JTextField();
        JTextField lastNameField = new JTextField();
        JTextField groupField = new JTextField();

        formPanel.add(new JLabel("Имя:"));
        formPanel.add(firstNameField);
        formPanel.add(new JLabel("Фамилия:"));
        formPanel.add(lastNameField);
        formPanel.add(new JLabel("Группа:"));
        formPanel.add(groupField);

        int result = JOptionPane.showConfirmDialog(this, formPanel,
                "Добавить студента", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String group = groupField.getText().trim();

            if (firstName.isEmpty() || lastName.isEmpty() || group.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Все поля должны быть заполнены!", "Ошибка",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            service.addStudent(firstName, lastName, group);
            journalChanged();
        }
    }

    private void showAddGradeDialog() {
        if (service.getAllStudents().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Нет студентов!");
            return;
        }
        if (service.getAllSubjects().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Нет предметов!");
            return;
        }

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Выбор студента
        JComboBox<String> studentCombo = new JComboBox<>();
        for (Student s : service.getAllStudents()) {
            studentCombo.addItem(s.getId() + " — " + s.getFullName() + " (" + s.getGroup() + ")");
        }

        // Выбор предмета
        JComboBox<String> subjectCombo = new JComboBox<>();
        for (Subject s : service.getAllSubjects()) {
            subjectCombo.addItem(s.getName());
        }

        // Выбор оценки
        JComboBox<Integer> gradeCombo = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});

        formPanel.add(new JLabel("Студент:"));
        formPanel.add(studentCombo);
        formPanel.add(new JLabel("Предмет:"));
        formPanel.add(subjectCombo);
        formPanel.add(new JLabel("Оценка:"));
        formPanel.add(gradeCombo);

        int result = JOptionPane.showConfirmDialog(this, formPanel,
                "Выставить оценку", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            int studentIdx = studentCombo.getSelectedIndex();
            int subjectIdx = subjectCombo.getSelectedIndex();
            int gradeValue = (Integer) gradeCombo.getSelectedItem();

            Student student = service.getAllStudents().get(studentIdx);
            Subject subject = service.getAllSubjects().get(subjectIdx);

            service.addGrade(student.getId(), subject, gradeValue);
            journalChanged();
        }
    }

    private void deleteSelectedStudent() {
        int row = studentTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Выберите студента для удаления");
            return;
        }
        int id = (int) studentTableModel.getValueAt(row, 0);
        Student student = service.findStudentById(id);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Удалить студента " + student.getFullName() + " и все его оценки?",
                "Подтверждение", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            service.removeStudent(id);
            journalChanged();
        }
    }

    // ===== ОБНОВЛЕНИЕ ДАННЫХ =====

    private void refreshAll() {
        filterStudents();
        refreshGradeTable();
        refreshStats();
    }

    private void journalChanged() {
        unsavedChanges = true;
        refreshAll();
        saveJournal();
    }

    private boolean saveJournal() {
        try {
            journalFile.save(service);
            unsavedChanges = false;
            return true;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Не удалось сохранить журнал.\n" + ex,
                    "Ошибка сохранения", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void refreshStudentTable(List<Student> students) {
        studentTableModel.setRowCount(0);
        for (Student s : students) {
            studentTableModel.addRow(new Object[]{
                    s.getId(),
                    s.getLastName(),
                    s.getFirstName(),
                    s.getGroup(),
                    s.getGrades().size(),
                    String.format("%.2f", s.getAverageGrade())
            });
        }
    }

    private void refreshGradeTable() {
        gradeTableModel.setRowCount(0);
        for (Student s : service.getAllStudents()) {
            for (Grade g : s.getGrades()) {
                gradeTableModel.addRow(new Object[]{
                        s.getFullName(),
                        s.getGroup(),
                        g.getSubject().getName(),
                        g.getValue(),
                        g.getDate().toString()
                });
            }
        }
    }

    private void refreshStats() {
        lblTotalStudents.setText(String.valueOf(service.getAllStudents().size()));
        lblTotalSubjects.setText(String.valueOf(service.getAllSubjects().size()));
        lblOverallAvg.setText(String.format("%.2f", service.getOverallAverage()));

        Student top = service.getTopStudent();
        if (top != null) {
            lblTopStudent.setText(top.getFullName() + " (" + String.format("%.2f", top.getAverageGrade()) + ")");
            lblTopStudent.setFont(new Font("SansSerif", Font.BOLD, 22));
        } else {
            lblTopStudent.setText("—");
        }
    }

    private void filterStudents() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            refreshStudentTable(service.getAllStudents());
        } else {
            refreshStudentTable(service.searchStudents(query));
        }
    }

    // ===== УТИЛИТЫ =====

    private JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bgColor.darker());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bgColor);
            }
        });

        return btn;
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setRowHeight(32);
        table.setSelectionBackground(new Color(220, 235, 255));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setGridColor(new Color(233, 236, 239));
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setBackground(new Color(248, 249, 250));
        header.setForeground(TEXT_PRIMARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, PRIMARY));

        return table;
    }

    // ===== MAIN =====

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            JournalFile journalFile = new JournalFile(Path.of("journal.dat"));
            try {
                StudentApp app = new StudentApp(journalFile.load(), journalFile);
                app.setVisible(true);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null,
                        "Не удалось открыть журнал.\n" + ex,
                        "Ошибка загрузки", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
