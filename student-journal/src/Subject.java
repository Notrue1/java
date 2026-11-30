public class Subject {
    private static int idCounter = 1;
    private int id;
    private String name;

    public Subject(String name) {
        this(idCounter, name);
    }

    Subject(int id, String name) {
        this.id = id;
        idCounter = Math.max(idCounter, id + 1);
        this.name = name;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Subject subject = (Subject) o;
        return id == subject.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
