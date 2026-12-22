package pk.edu.comsats.csc418;

public class Calculator {

    /** Personal formula for N = 185: score(x) = 7x + 3. */
    public long score(int x) {
        return (long) x * 7 + 3;
    }

    public int add(int a, int b) {
        return a + b;
    }

    public int subtract(int a, int b) {
        return a - b;
    }

    public int multiply(int a, int b) {
        return a * b;
    }

    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return a / b;
    }
}
