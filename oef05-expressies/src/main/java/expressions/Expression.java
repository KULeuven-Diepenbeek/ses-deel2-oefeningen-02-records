package expressions;

public sealed interface Expression permits Literal, Power, Product, Sum, Variable {
    int priority();

    boolean contains(Variable var);

}