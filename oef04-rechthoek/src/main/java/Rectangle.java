public record Rectangle(Coordinate topLeft, Coordinate bottomRight) {
    public Rectangle {
        if (!(topLeft.x() < bottomRight.x() && topLeft.y() > bottomRight.y()))
            throw new IllegalArgumentException();
    }
    public Coordinate topRight() {
        return new Coordinate(bottomRight.x(), topLeft.y());
    }
    public Coordinate bottomLeft() {
        return new Coordinate(topLeft.x(), bottomRight.y());
    }
    public boolean contains(Coordinate coord) {
        return between(topLeft().x(), coord.x(), bottomRight.x()) &&
                between(bottomRight.y(), coord.y(), topLeft.y());
    }
    private static boolean between(double min, double c, double max) {
        return min <= c && c <= max;
    }
    public boolean overlapsWith(Rectangle other) {
        if (contains(other.topLeft()) || contains(other.topRight()) ||
                contains(other.bottomLeft()) || contains(other.bottomRight()))
            return true;
        if (other.contains(this.topLeft()) || other.contains(this.topRight()) ||
                other.contains(this.bottomLeft()) || other.contains(this.bottomRight()))
            return true;
        return false;
    }
}
