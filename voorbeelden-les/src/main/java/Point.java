import java.util.Objects;

public record Point(double x, double y) {
    public Point {
        if (x < 0) throw new IllegalArgumentException("Must be non-negative");
        if (y < 0) throw new IllegalArgumentException("Must be non-negative");
    }

    public Point move(double dx, double dy) {
        return new Point(x + dx, y + dy);
    }
}
