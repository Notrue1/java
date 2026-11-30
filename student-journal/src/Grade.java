import java.time.LocalDate;

public class Grade {
    private Student student;
    private Subject subject;
    private int value; // 1-5
    private LocalDate date;

    public Grade(Student student, Subject subject, int value) {
        this(student, subject, value, LocalDate.now());
    }

    Grade(Student student, Subject subject, int value, LocalDate date) {
        if (value < 1 || value > 5) {
            throw new IllegalArgumentException("Оценка должна быть от 1 до 5");
        }
        this.student = student;
        this.subject = subject;
        this.value = value;
        this.date = date;
    }

    public Student getStudent() { return student; }
    public Subject getSubject() { return subject; }
    public int getValue() { return value; }
    public LocalDate getDate() { return date; }

    @Override
    public String toString() {
        return String.format("%s — %s: %d (%s)",
                student.getFullName(), subject.getName(), value, date);
    }
}
