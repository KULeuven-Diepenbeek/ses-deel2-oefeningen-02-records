package program;

import expressions.Expression;

public record While(Expression cond, Statement body) implements Statement {
}
