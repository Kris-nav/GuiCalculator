/**
 * subclass
 */

public class CalculatorEngine implements CalculatorOperations {

    private double result;

    public CalculatorEngine() {
        this.result = 0;
    }

    @Override
    public double add(double a, double b) {
        result = a + b;
        return result;
    }

    @Override
    public double subtract(double a, double b) {
        result = a - b;
        return result;
    }

    @Override
    public double multiply(double a, double b) {
        result = a * b;
        return result;
    }

    @Override
    public double divide(double a, double b) {
        if (b == 0) {
            throw new ArithmeticException("Cannot divide by zero");
        }
        result = a / b;
        return result;
    }

    @Override
    public double negate(double a) {
        result = -a;
        return result;
    }

    @Override
    public void clear() {
        result = 0;
    }

    public double getResult() {
        return result;
    }

    /**
     * Formats a double result: removes unnecessary decimal points.
     */
    public String formatResult(double value) {
        if (value == (long) value) {
            return String.valueOf((long) value);
        } else {
            return String.valueOf(value);
        }
    }
}
