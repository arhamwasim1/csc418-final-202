package pk.edu.comsats.csc418;

public class Calculator {
    // Personal formula for FA23-BSE-202 (N = 202)
    static final int K = 6; // (202 mod 9) + 2
    static final int C = 7; // 202 mod 13

    public int add(int a, int b) { return a + b; }

    public int subtract(int a, int b) { return a - b; }

    public int multiply(int a, int b) { return a * b; }

    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return a / b;
    }

    /** score(x) = x * K + C. long avoids overflow for large x. */
    public long score(int x) {
        return (long) x * K + C;
    }
}
