package expressions;

import java.util.ArrayList;
import java.util.Map;
import java.util.NoSuchElementException;

public class ExpressionUtils {

    /**
     * prettyPrint expr, met haakjes toe als prioriteit van expr lager is dan outerPriority.
     */
    private static String prettyPrintWithParens(Expression expr, int outerPriority) {
        String innerStr = prettyPrint(expr);
        if (expr.priority() < outerPriority) return "(" + innerStr + ")";
        return innerStr;
    }

    public static String prettyPrint(Expression expr) {
        return switch(expr) {
            case Literal(double value) -> "" + value;
            case Variable(String name) -> name;
            case Power(Expression base, Literal exponent) ->
                    prettyPrintWithParens(base, expr.priority()) + "^" + prettyPrint(exponent);
            case Product(var left, var right) ->
                    prettyPrintWithParens(left, expr.priority()) + " * " + prettyPrintWithParens(right, expr.priority());
            case Sum(var left, var right) ->
                    prettyPrintWithParens(left, expr.priority()) + " + " + prettyPrintWithParens(right, expr.priority());
        };
    }

    public static Expression simplify(Expression expr) {
        return switch(expr) {
            case Literal literal -> literal;
            case Variable variable -> variable;

            /* Vereenvoudigen van macht */
            case Power(Literal(var base), Literal(var exp)) -> new Literal(Math.pow(base, exp));
            case Power(Expression base, Literal(var exp)) when exp == 0 -> new Literal(1.0);
            case Power(Expression base, Literal(var exp)) when exp == 1 -> simplify(base);
            case Power(Expression base, Literal exp) -> new Power(simplify(base), exp);

            /* Vereenvoudigen van product */
            // 3 * 2 => 6 */
            case Product(Literal(var v1), Literal(var v2)) -> new Literal(v1 * v2);
            // 3 * (2 * ...) => 6 * ...
            case Product(Literal(var v1), Product(Literal(var v2), var rest)) -> simplify(new Product(new Literal(v1 * v2), rest));
            // 0 * ... => 0
            case Product(Literal(var v), Expression right) when v == 0 -> new Literal(0);
            // 1 * ... => ...
            case Product(Literal(var v), Expression right) when v == 1 -> simplify(right);
            // ... * 0 => 0
            case Product(Expression left, Literal(var v)) when v == 0 -> new Literal(0);
            // ... * 1 => ...
            case Product(Expression left, Literal(var v)) when v == 1 -> simplify(left);
            // ... * 7 => 7 * ...  (constanten naar links brengen)
            case Product(Expression left, Literal right) -> simplify(new Product(right, simplify(left)));
            // ... * ... => beide factoren afzonderlijk vereenvoudigen
            case Product(Expression left, Expression right) -> new Product(simplify(left), simplify(right));

            /* Vereenvoudigen van som */
            // 3 + 2 => 5
            case Sum(Literal(var v1), Literal(var v2)) -> new Literal(v1 + v2);
            // 3 + (2 + ...) => 5 + ...
            case Sum(Literal(var v1), Sum(Literal(var v2), var rest)) -> simplify(new Sum(new Literal(v1 + v2), rest));
            // 0 + ... => ...
            case Sum(Literal(var v), Expression right) when v == 0 -> simplify(right);
            // ... + 0 => ...
            case Sum(Expression left, Literal(var v)) when v == 0 -> simplify(left);
            // ... + 3 => 3 + ...  (constante termen naar links brengen)
            case Sum(Expression left, Literal right) -> simplify(new Sum(right, simplify(left)));
            // ... + ... => beide termen afzonderlijk vereenvoudigen
            case Sum(Expression left, Expression right) -> new Sum(simplify(left), simplify(right));
        };
    }

    public static double evaluate(Expression expr, Map<Variable, Double> assignments) {
        return switch(expr) {
            case Literal(var value) -> value;
            case Variable var -> assignments.get(var);
            case Sum(var left, var right) -> evaluate(left, assignments) + evaluate(right, assignments);
            case Product(var left, var right) -> evaluate(left, assignments) * evaluate(right, assignments);
            case Power(var base, var exp) -> Math.pow(evaluate(base, assignments), evaluate(exp, assignments));
        };
    }

    public static Expression differentiate(Expression expr, Variable var) {
        // Optimalisatie: als expressie niet afhangt van variabele, is het resultaat sowieso 0
        if (!expr.contains(var)) return new Literal(0);

        return simplify(switch(expr) {
            // d/dx c = 0
            case Literal _ ->
                    new Literal(0);
            // d/dx f(x)^c = c * f(x)^(c-1) * d/dx f(x)
            case Power(Expression base, Literal(var exp)) when base.contains(var) ->
                    simplify(new Product(new Literal(exp), new Product(new Power(base, new Literal(exp - 1)), differentiate(base, var))));
            // d/dx y^c = 0
            case Power(Expression _, Literal(var _)) ->
                    new Literal(0);
            // d/dx (f(x) * g(x)) = d/dx f(x) * g(x) + f(x) * d/dx g(x)
            case Product(Expression left, Expression right) ->
                    simplify(new Sum(
                            simplify(new Product(differentiate(left, var), right)),
                            simplify(new Product(left, differentiate(right, var)))));
            // d/dx (f(x) + g(x)) = d/dx f(x) + d/dx g(x)
            case Sum(Expression left, Expression right) ->
                    simplify(new Sum(differentiate(left, var), differentiate(right, var)));
            // d/dx x = 1
            case Variable variable when variable.equals(var) ->
                    new Literal(1);
            // d/dx y = 0
            case Variable _ ->
                    new Literal(0);
        });
    }
}