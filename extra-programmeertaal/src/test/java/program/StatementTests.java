package program;

import org.junit.jupiter.api.Test;
import expressions.*;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

public class StatementTests {

    private static class DummyExecutionState implements ExecutionState {

        private final Map<Variable, Double> variableValues = new HashMap<>();
        private final List<String> output = new ArrayList<>();

        @Override
        public Map<Variable, Double> variableValues() {
            return Collections.unmodifiableMap(variableValues);
        }

        @Override
        public void print(double value) {
            output.add(String.valueOf(value));
        }

        public List<String> getOutput() {
            return List.copyOf(output);
        }

        @Override
        public void setVariable(Variable var, double newValue) {
            variableValues.put(var, newValue);
        }
    }

    @Test
    public void testAssign() {
        var x = new Variable("x");
        var state = new DummyExecutionState();
        var interpreter = new Interpreter(state);
        state.setVariable(x, 1.0);

        Assign assign = new Assign(x, new Literal(3.0));
        interpreter.execute(assign);
        assertThat(state.getCurrentValue(x)).isEqualTo(3.0);
    }

    @Test
    public void testSequence() {
        var x = new Variable("x");
        var state = new DummyExecutionState();
        var interpreter = new Interpreter(state);

        var program = new Sequence(List.of(
                new Assign(x, new Literal(0.0)), // x = 0
                new Print(x),
                new Assign(x, new Sum(x, new Literal(1.0))), // x += 1
                new Print(x),
                new Assign(x, new Sum(x, new Literal(5.0))),  // x += 5
                new Print(x)
        ));

        interpreter.execute(program);
        assertThat(state.getOutput()).containsExactly("0.0", "1.0", "6.0");
    }

    @Test
    public void testIfTrue() {
        var x = new Variable("x");
        var state = new DummyExecutionState();
        var interpreter = new Interpreter(state);

        var program = new If(x,
                new Print(new Literal(100)),
                new Print(new Literal(200)));

        state.setVariable(x, 1.0);
        interpreter.execute(program);
        assertThat(state.getOutput()).containsExactly("100.0");
    }

    @Test
    public void testIfFalse() {
        var x = new Variable("x");
        var state = new DummyExecutionState();
        var interpreter = new Interpreter(state);

        var program = new If(x,
                new Print(new Literal(100)),
                new Print(new Literal(200)));

        state.setVariable(x, 0.0);
        interpreter.execute(program);
        assertThat(state.getOutput()).containsExactly("200.0");
    }

    @Test
    public void testWhile() {
        var x = new Variable("x");
        var state = new DummyExecutionState();
        var interpreter = new Interpreter(state);

        var program = new While(x,
                new Sequence(List.of(
                        new Print(x),
                        new Assign(x, new Sum(x, new Literal(-1.0)))
                ))
        );

        state.setVariable(x, 5);
        interpreter.execute(program);
        assertThat(state.getOutput()).containsExactly(
                "5.0", "4.0", "3.0", "2.0", "1.0");
    }
}
