public class DogLauncher {
    public static void main(String[] args) {
        Dog[] dogs = new Dog[3];
        dogs[0] = new Dog(5);
        dogs[1] = new Dog(15);
        dogs[2] = new Dog(150);
        Dog.maxDog(dogs[1], dogs[2]).makeNoise();
        dogs[0].maxDogInstance(dogs[1]).makeNoise();
    }
}