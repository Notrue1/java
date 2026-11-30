import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class JournalFile {
    private static final int FORMAT_VERSION = 1;
    private final Path file;

    JournalFile(Path file) {
        this.file = file.toAbsolutePath();
    }

    StudentService load() throws IOException {
        StudentService service = new StudentService();
        if (Files.notExists(file)) {
            service.loadDemoData();
            return service;
        }

        try (DataInputStream input = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(file)))) {
            if (input.readInt() != FORMAT_VERSION) {
                throw new IOException("Неизвестная версия файла журнала.");
            }

            Map<Integer, Subject> subjects = new HashMap<>();
            int subjectCount = readCount(input);
            for (int i = 0; i < subjectCount; i++) {
                int id = input.readInt();
                Subject subject = new Subject(id, input.readUTF());
                if (id <= 0 || subjects.putIfAbsent(id, subject) != null) {
                    throw new IOException("Неверный идентификатор предмета.");
                }
                service.restoreSubject(subject);
            }

            int studentCount = readCount(input);
            for (int i = 0; i < studentCount; i++) {
                int id = input.readInt();
                if (id <= 0 || service.findStudentById(id) != null) {
                    throw new IOException("Неверный идентификатор студента.");
                }
                Student student = new Student(id, input.readUTF(), input.readUTF(), input.readUTF());
                int gradeCount = readCount(input);
                for (int j = 0; j < gradeCount; j++) {
                    Subject subject = subjects.get(input.readInt());
                    if (subject == null) {
                        throw new IOException("В журнале есть оценка без предмета.");
                    }
                    int value = input.readInt();
                    LocalDate date = LocalDate.ofEpochDay(input.readLong());
                    student.addGrade(new Grade(student, subject, value, date));
                }
                service.restoreStudent(student);
            }
            if (input.read() != -1) {
                throw new IOException("В файле журнала есть лишние данные.");
            }
        } catch (IllegalArgumentException | DateTimeException ex) {
            throw new IOException("Некорректная оценка или дата в файле журнала.", ex);
        }
        return service;
    }

    void save(StudentService service) throws IOException {
        Path temporaryFile = Files.createTempFile(file.getParent(), "journal-", ".tmp");
        try {
            try (DataOutputStream output = new DataOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(temporaryFile)))) {
                output.writeInt(FORMAT_VERSION);
                List<Subject> subjects = service.getAllSubjects();
                output.writeInt(subjects.size());
                for (Subject subject : subjects) {
                    output.writeInt(subject.getId());
                    output.writeUTF(subject.getName());
                }

                List<Student> students = service.getAllStudents();
                output.writeInt(students.size());
                for (Student student : students) {
                    output.writeInt(student.getId());
                    output.writeUTF(student.getFirstName());
                    output.writeUTF(student.getLastName());
                    output.writeUTF(student.getGroup());
                    List<Grade> grades = student.getGrades();
                    output.writeInt(grades.size());
                    for (Grade grade : grades) {
                        output.writeInt(grade.getSubject().getId());
                        output.writeInt(grade.getValue());
                        output.writeLong(grade.getDate().toEpochDay());
                    }
                }
            }
            try {
                Files.move(temporaryFile, file,
                        StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    private int readCount(DataInputStream input) throws IOException {
        int count = input.readInt();
        if (count < 0) {
            throw new IOException("Некорректное число записей.");
        }
        return count;
    }
}
