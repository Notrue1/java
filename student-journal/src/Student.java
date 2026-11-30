import java.util.*;

public class Student {
    private static int idCounter = 1;
    private int id;
    private String firstName;
    private String lastName;
    private String group;
    private List<Grade> grades;

    public Student(String firstName, String lastName, String group) {
        this(idCounter, firstName, lastName, group);
    }

    Student(int id, String firstName, String lastName, String group) {
        this.id = id;
        idCounter = Math.max(idCounter, id + 1);
        this.firstName = firstName;
        this.lastName = lastName;
        this.group = group;
        this.grades = new ArrayList<>();
    }

    public int getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getGroup() { return group; }
    public List<Grade> getGrades() { return Collections.unmodifiableList(grades); }

    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setGroup(String group) { this.group = group; }

    public void addGrade(Grade grade) {
        grades.add(grade);
    }

    void removeGradesForSubject(int subjectId) {
        grades.removeIf(grade -> grade.getSubject().getId() == subjectId);
    }

    public double getAverageGrade() {
        if (grades.isEmpty()) return 0.0;
        return grades.stream()
                .mapToInt(Grade::getValue)
                .average()
                .orElse(0.0);
    }

    public String getFullName() {
        return lastName + " " + firstName;
    }

    @Override
    public String toString() {
        return String.format("[%d] %s (группа: %s, ср. балл: %.2f)",
                id, getFullName(), group, getAverageGrade());
    }
}
