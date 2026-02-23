package expressions;

public record Power(Expression base, Literal power) implements Expression {
    @Override
    public int priority() {
        return 30;
    }

    @Override
    public boolean contains(Variable var) {
        return base.contains(var);
    }

    @Override
    public String toString() {
        return ExpressionUtils.prettyPrint(this);
    }
}
