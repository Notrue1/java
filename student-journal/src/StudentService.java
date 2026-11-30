import java.util.*;
import java.util.stream.Collectors;

public class StudentService {
    private List<Student> students;
    private List<Subject> subjects;

    public StudentService() {
        this.students = new ArrayList<>();
        this.subjects = new ArrayList<>();
    }

    // ===== Студенты =====

    public Student addStudent(String firstName, String lastName, String group) {
        Student student = new Student(firstName, lastName, group);
        students.add(student);
        return student;
    }

    void restoreStudent(Student student) {
        students.add(student);
    }

    public boolean removeStudent(int id) {
        return students.removeIf(s -> s.getId() == id);
    }

    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(students);
    }

    public Student findStudentById(int id) {
        return students.stream()
                .filter(s -> s.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public List<Student> searchStudents(String query) {
        String lower = query.toLowerCase(Locale.ROOT).trim();
        return students.stream()
                .filter(s -> s.getFullName().toLowerCase(Locale.ROOT).contains(lower)
                        || s.getGroup().toLowerCase(Locale.ROOT).contains(lower))
                .collect(Collectors.toList());
    }

    // ===== Предметы =====

    public Subject addSubject(String name) {
        // Проверка на дубликат
        boolean exists = subjects.stream()
                .anyMatch(s -> s.getName().equalsIgnoreCase(name));
        if (exists) return null;

        Subject subject = new Subject(name);
        subjects.add(subject);
        return subject;
    }

    public boolean removeSubject(int id) {
        if (!subjects.removeIf(s -> s.getId() == id)) {
            return false;
        }
        for (Student student : students) {
            student.removeGradesForSubject(id);
        }
        return true;
    }

    void restoreSubject(Subject subject) {
        subjects.add(subject);
    }

    public List<Subject> getAllSubjects() {
        return Collections.unmodifiableList(subjects);
    }

    // ===== Оценки =====

    public Grade addGrade(int studentId, Subject subject, int value) {
        Student student = findStudentById(studentId);
        if (student == null || !subjects.contains(subject)) return null;

        Grade grade = new Grade(student, subject, value);
        student.addGrade(grade);
        return grade;
    }

    public List<Grade> getGradesForStudent(int studentId) {
        Student student = findStudentById(studentId);
        if (student == null) return Collections.emptyList();
        return student.getGrades();
    }

    public double getAverageGrade(int studentId) {
        Student student = findStudentById(studentId);
        if (student == null) return 0.0;
        return student.getAverageGrade();
    }

    // ===== Статистика =====

    public Student getTopStudent() {
        return students.stream()
                .filter(s -> !s.getGrades().isEmpty())
                .max(Comparator.comparingDouble(Student::getAverageGrade))
                .orElse(null);
    }

    public double getOverallAverage() {
        return students.stream()
                .flatMap(s -> s.getGrades().stream())
                .mapToInt(Grade::getValue)
                .average()
                .orElse(0.0);
    }

    // ===== Демо-данные =====

    public void loadDemoData() {
        Subject math = addSubject("Математика");
        Subject physics = addSubject("Физика");
        Subject history = addSubject("История");
        Subject programming = addSubject("Программирование");
        Subject english = addSubject("Английский язык");

        Student s1 = addStudent("Иван", "Петров", "ИТ-21");
        Student s2 = addStudent("Мария", "Сидорова", "ИТ-21");
        Student s3 = addStudent("Алексей", "Козлов", "ИТ-22");
        Student s4 = addStudent("Елена", "Новикова", "ИТ-22");
        Student s5 = addStudent("Дмитрий", "Волков", "ИТ-21");

        addGrade(s1.getId(), math, 4);
        addGrade(s1.getId(), physics, 5);
        addGrade(s1.getId(), programming, 5);
        addGrade(s1.getId(), english, 4);

        addGrade(s2.getId(), math, 5);
        addGrade(s2.getId(), physics, 4);
        addGrade(s2.getId(), history, 5);
        addGrade(s2.getId(), programming, 5);

        addGrade(s3.getId(), math, 3);
        addGrade(s3.getId(), physics, 3);
        addGrade(s3.getId(), history, 4);

        addGrade(s4.getId(), math, 5);
        addGrade(s4.getId(), physics, 5);
        addGrade(s4.getId(), history, 5);
        addGrade(s4.getId(), programming, 5);
        addGrade(s4.getId(), english, 5);

        addGrade(s5.getId(), math, 4);
        addGrade(s5.getId(), programming, 4);
    }
}
