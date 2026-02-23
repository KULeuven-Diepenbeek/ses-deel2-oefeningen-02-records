package expressions;

public record Variable(String name) implements Expression {
    @Override
    public int priority() {
        return 100;
    }

    @Override
    public boolean contains(expressions.Variable var) {
        return this.equals(var);
    }

    @Override
    public String toString() {
        return ExpressionUtils.prettyPrint(this);
    }
}
