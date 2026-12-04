package location;

public class Location {
    private float x, y;

    public Location(float x, float y) {
        setX(x);
        setY(y);
    }

    private void setX(float x) {
        if (x < 1 || x > 100) {
            throw new IllegalArgumentException("x must be in [1, 100]");
        }
        this.x = x;
    }
    private void setY(float y) {
        if (y < 1 || y > 100) {
            throw new IllegalArgumentException("y must be in [1, 100]");
        }
        this.y = y;
    }

    private float getX() {
        return x;
    }
    private float getY() {
        return y;
    }

    static public float distanceBetween(Location a, Location b) {
        float dx = b.getX() - a.getX();
        float dy = b.getY() - a.getY();

        return (float)Math.sqrt(dx * dx + dy * dy);
    }
}
