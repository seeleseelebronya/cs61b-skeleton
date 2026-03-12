public class Dog {
    public int weightInPonds;
    public static String binomen = "Canis familiaris";

    public Dog(int w) {
        weightInPonds = w;
    }

    public void makeNoise() {
        if (weightInPonds < 10) {
            System.out.println("yipyipyip!");
        } else if (weightInPonds < 30) {
            System.out.println("Bark!");
        } else {
            System.out.println("woooolf!");
        }
    }

    public static Dog maxDog(Dog dog1, Dog dog2) {
        if (dog1.weightInPonds < dog2.weightInPonds) {
            return dog2;
        }
        return dog1;
    }

    public Dog maxDogInstance(Dog dog2) {
        if (this.weightInPonds < dog2.weightInPonds) {
            return dog2;
        }
        return this;
    }
}