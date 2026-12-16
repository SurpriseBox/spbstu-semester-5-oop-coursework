package task1;

public class FlyStrategy implements MovementStrategy {
    private static final double SPEED = 10.0;

    @Override
    public String getName() {
        return "полёт";
    }

    @Override
    public void move(Point from, Point to) {
        double distance = from.distanceTo(to);
        double time = distance / SPEED;
        System.out.printf(
                "Летит от %s до %s (расстояние %.2f, время %.2f)%n",
                from, to, distance, time
        );
    }
}
