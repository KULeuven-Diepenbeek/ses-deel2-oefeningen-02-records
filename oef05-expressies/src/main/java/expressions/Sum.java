package expressions;

public record Sum(Expression left, Expression right) implements Expression {
    @Override
    public int priority() {
        return 10;
    }

    @Override
    public boolean contains(Variable var) {
        return left.contains(var) || right.contains(var);
    }

    @Override
    public String toString() {
        return ExpressionUtils.prettyPrint(this);
    }
}
