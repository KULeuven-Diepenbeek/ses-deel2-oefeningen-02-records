package program;

import expressions.Expression;

public record Print(Expression expr) implements Statement {
}
