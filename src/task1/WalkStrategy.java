package task1;

public class WalkStrategy implements MovementStrategy {
    private static final double SPEED = 1.0;

    @Override
    public String getName() {
        return "пешком";
    }

    @Override
    public void move(Point from, Point to) {
        double distance = from.distanceTo(to);
        double time = distance / SPEED;
        System.out.printf(
                "Идёт пешком от %s до %s (расстояние %.2f, время %.2f)%n",
                from, to, distance, time
        );
    }
}
