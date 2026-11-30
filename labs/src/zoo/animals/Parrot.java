package zoo.animals;

public class Parrot extends Animal {
    public Parrot(String name) {
        super(name);
    }

    @Override
    public String getFood() {
        return "зерно";
    }

    @Override
    public String makeSound() {
        return "Привет!";
    }
}
