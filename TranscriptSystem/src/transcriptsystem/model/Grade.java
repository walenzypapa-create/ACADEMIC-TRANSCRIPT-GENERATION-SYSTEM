package transcriptsystem.model;

/**
 * Letter grades and their corresponding grade points on a 4.0 scale,
 * consistent with typical Ghanaian university grading conventions.
 */
public enum Grade {
    A(4.0), B_PLUS(3.5), B(3.0), C_PLUS(2.5), C(2.0), D_PLUS(1.5), D(1.0), F(0.0);

    private final double points;

    Grade(double points) {
        this.points = points;
    }

    public double getPoints() {
        return points;
    }

    public String getLabel() {
        return name().replace("_PLUS", "+");
    }

    @Override
    public String toString() {
        return getLabel();
    }
}
