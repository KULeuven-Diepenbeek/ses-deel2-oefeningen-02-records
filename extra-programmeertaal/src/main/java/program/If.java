package program;

import expressions.Expression;

public record If(Expression cond, Statement thenBranch, Statement elseBranch) implements Statement {
}
