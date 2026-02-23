package expressions;

public record Literal(double value) implements Expression {
    @Override
    public int priority() {
        return 100;
    }

    @Override
    public boolean contains(Variable var) {
        return false;
    }

    @Override
    public String toString() {
        return ExpressionUtils.prettyPrint(this);
    }
}
