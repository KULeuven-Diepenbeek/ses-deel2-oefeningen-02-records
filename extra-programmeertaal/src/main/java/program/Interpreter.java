package program;

import expressions.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Interpreter {

    private static class DefaultExecutionState implements ExecutionState {

        private final Map<Variable, Double> variableValues = new HashMap<>();

        @Override
        public Map<Variable, Double> variableValues() {
            return Collections.unmodifiableMap(variableValues);
        }

        @Override
        public void print(double value) {
            IO.println(value);
        }

        @Override
        public void setVariable(Variable var, double newValue) {
            variableValues.put(var, newValue);
        }
    }


    public Interpreter() {
        this(new DefaultExecutionState());
    }

    public Interpreter(ExecutionState state) {
        this.state = state;
    }

    private ExecutionState state;

    public ExecutionState getState() {
        return this.state;
    }

    public void setState(ExecutionState state) {
        this.state = state;
    }

    public void execute(Statement statement) {
        switch(statement) {
            case Print(Expression expr) ->
                    state.print(ExpressionUtils.evaluate(expr, state.variableValues()));
            case Assign(Variable var, Expression expr) ->
                    state.setVariable(var, ExpressionUtils.evaluate(expr, state.variableValues()));
            case If(Expression cond, Statement thenBranch, Statement elseBranch) -> {
                if (ExpressionUtils.evaluate(cond, state.variableValues()) != 0) {
                    execute(thenBranch);
                } else {
                    execute(elseBranch);
                }
            }
            case While(Expression cond, Statement body) -> {
                while (ExpressionUtils.evaluate(cond, state.variableValues()) != 0) {
                    execute(body);
                }
            }
            case Sequence(List<Statement> statements) -> {
                for (var st : statements) {
                    execute(st);
                }
            }
        }
    }

    static void main() {
        var xvar = new Variable("x");
        var program = new Sequence(List.of(
                new Assign(xvar, new Literal(5)), // x = 5
                new While(xvar,                      // while x != 0:
                        new Sequence(List.of(
                                new Print(xvar),                 // print(x)
                                new Assign(xvar, new Sum(xvar, new Literal(-1))) // x = x - 1
                        ))
                )
        ));
        new Interpreter().execute(program);
    }

}
