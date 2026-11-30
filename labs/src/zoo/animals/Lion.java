package zoo.animals;

public class Lion extends Animal {
    public Lion(String name) {
        super(name);
    }

    @Override
    public String getFood() {
        return "мясо";
    }

    @Override
    public String makeSound() {
        return "Р-р-р!";
    }
}
