package program;

import expressions.Expression;
import expressions.Variable;

public record Assign(Variable var, Expression expr) implements Statement {
}
