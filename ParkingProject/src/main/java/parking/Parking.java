package parking;

public class Parking {
    private final Car[] places = new Car[20];

    public boolean isFree(int index) {
        return index >= 0 && index < places.length && places[index] == null;
    }

    public boolean park(int index, Car car) {
        if (!isFree(index)) {
            return false;
        }
        places[index] = car;
        car.setPlace(index);
        return true;
    }

    public Car remove(int index) {
        if (index < 0 || index >= places.length) {
            return null;
        }
        Car car = places[index];
        places[index] = null;
        if (car != null) {
            car.setPlace(-1);
        }
        return car;
    }

    public Car getCar(int index) {
        if (index < 0 || index >= places.length) {
            return null;
        }
        return places[index];
    }

    public int getFreeCount() {
        int count = 0;
        for (Car car : places) {
            if (car == null) {
                count++;
            }
        }
        return count;
    }
}
