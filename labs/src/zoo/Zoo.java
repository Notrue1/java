package zoo;

import java.util.List;
import zoo.animals.Animal;
import zoo.animals.Feedable;
import zoo.animals.Lion;
import zoo.animals.Parrot;

public class Zoo {
    public static void main(String[] args) {
        List<Animal> animals = List.of(new Lion("Лев"), new Parrot("Попугай"));
        for (Animal animal : animals) {
            System.out.println(animal.getName() + " говорит: " + animal.makeSound());
            feed(animal);
        }
    }

    private static void feed(Feedable animal) {
        System.out.println("Корм: " + animal.getFood());
    }
}
