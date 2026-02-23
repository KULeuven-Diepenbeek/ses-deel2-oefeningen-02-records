package program;

import expressions.Variable;

import java.util.Map;

public interface ExecutionState {
    default double getCurrentValue(Variable var) {
        return variableValues().get(var);
    }

    Map<Variable, Double> variableValues();

    void print(double value);

    void setVariable(Variable var, double newValue);
}
