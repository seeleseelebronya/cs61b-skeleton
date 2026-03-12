public class DogProblem {
    public static void main(String[] args) {
        Dog[] dogs = new Dog[]{
                new Dog(10),
                new Dog(15),
                new Dog(20),
                new Dog(15),
                new Dog(10),
                new Dog(20),
                new Dog(22),
                new Dog(10),
        };
        Dog[] largerDogs = largerThanFourNeighbors(dogs);

        for (int i = 0; i < largerDogs.length; i++){
            System.out.println(largerDogs[i].weightInPonds);
        }
    }

    public static Dog[] largerThanFourNeighbors(Dog[] dogs) {
        Dog[] returnDogs = new Dog[dogs.length];
        int count = 0;

        for (int i = 0; i < dogs.length; i++) {
            // Compare current dog with neighbors
            boolean isLarger = true;
            for (int j = -2; j <= 2; j++) {
                if (i + j < 0) {
                    continue;
                }
                if (i + j >= dogs.length) {
                    break;
                }
                if (j == 0) {
                    continue;
                }
                if (dogs[i + j].weightInPonds > dogs[i].weightInPonds) {
                    isLarger = false;
                    break;
                }
            }
            // Add current dog to returnDogs if it's larger than four neighbors
            if (isLarger) {
                returnDogs[count] = dogs[i];
                count++;
            }
        }

        // Delete the null elements in returnDogs
        Dog[] dogsWithoutNulls = new Dog[count];
        for (int i = 0; i < count; i++) {
            dogsWithoutNulls[i] = returnDogs[i];
        }
        returnDogs = dogsWithoutNulls;

        return returnDogs;
    }
}
