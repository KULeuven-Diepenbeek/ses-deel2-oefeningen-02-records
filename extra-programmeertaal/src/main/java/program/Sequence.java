package program;

import java.util.List;

public record Sequence(List<Statement> statements) implements Statement {
    public Sequence {
        statements = List.copyOf(statements);
    }
}
