package task1;

public class Hero {
    private final String name;
    private MovementStrategy movementStrategy;

    public Hero(String name, MovementStrategy movementStrategy) {
        this.name = name;
        this.movementStrategy = movementStrategy;
    }

    public String getName() {
        return name;
    }

    public MovementStrategy getMovementStrategy() {
        return movementStrategy;
    }

    public void setMovementStrategy(MovementStrategy movementStrategy) {
        this.movementStrategy = movementStrategy;
        System.out.printf("Герой %s сменил способ перемещения: %s%n", name, movementStrategy.getName());
    }

    public void move(Point from, Point to) {
        if (movementStrategy == null) {
            throw new IllegalStateException("Способ перемещения не задан");
        }
        System.out.printf("%s перемещается (%s):%n", name, movementStrategy.getName());
        movementStrategy.move(from, to);
    }
}
