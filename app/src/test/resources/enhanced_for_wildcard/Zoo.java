import java.util.List;

import animals.Animal;

@SuppressWarnings("unused")
class Zoo {
    List<Animal> animals;
    List<? extends Animal> someAnimals;
    List<? super Animal> superAnimals;
    List<?> anyAnimals;

    void allSpeak() {
        for (Animal a : animals) {
            a.speak();
        }
    }

    void someSpeak() {
        for (Animal a : someAnimals) {
            a.speak();
        }
    }

    void someSuperToString() {
        for (Object o : superAnimals) {
            o.toString();
        }
    }

    void anyToString() {
        for (Object o : anyAnimals) {
            o.toString();
        }
    }
}
