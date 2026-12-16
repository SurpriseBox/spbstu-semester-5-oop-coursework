package task1;

public class HorseStrategy implements MovementStrategy {
    private static final double SPEED = 4.0;

    @Override
    public String getName() {
        return "на лошади";
    }

    @Override
    public void move(Point from, Point to) {
        double distance = from.distanceTo(to);
        double time = distance / SPEED;
        System.out.printf(
                "Едет на лошади от %s до %s (расстояние %.2f, время %.2f)%n",
                from, to, distance, time
        );
    }
}
