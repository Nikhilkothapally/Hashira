import java.io.*;
import java.math.BigInteger;
import java.util.*;

public class Hashira {

    // Function to decode a value from given base to decimal (BigInteger)
    private static BigInteger decode(String value, int base) {
        return new BigInteger(value, base);
    }

    // Function to compute constant term using Lagrange interpolation at x=0
    private static BigInteger lagrangeConstant(List<Integer> xs, List<BigInteger> ys) {
        BigInteger result = BigInteger.ZERO;

        for (int i = 0; i < xs.size(); i++) {
            BigInteger term = ys.get(i);
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < xs.size(); j++) {
                if (i != j) {
                    numerator = numerator.multiply(BigInteger.valueOf(-xs.get(j)));
                    denominator = denominator.multiply(BigInteger.valueOf(xs.get(i) - xs.get(j)));
                }
            }
            // term * (num/den)
            term = term.multiply(numerator).divide(denominator);
            result = result.add(term);
        }

        return result;
    }

    // Minimal JSON-like parser for this fixed format
    private static Map<String, String[]> parseInput(String input) {
        Map<String, String[]> data = new LinkedHashMap<>();

        input = input.replaceAll("[{}\"]", ""); // strip { } and quotes
        String[] lines = input.split(",");

        String currentKey = "";
        String base = "";
        String value = "";

        for (String line : lines) {
            line = line.trim();
            if (line.contains(":")) {
                String[] parts = line.split(":");
                if (parts.length < 2) continue;

                String key = parts[0].trim();
                String val = parts[1].trim();

                if (key.equals("n") || key.equals("k")) {
                    data.put(key, new String[]{val});
                } else if (key.matches("\\d+")) {
                    currentKey = key;
                } else if (key.equals("base")) {
                    base = val;
                } else if (key.equals("value")) {
                    value = val;
                    data.put(currentKey, new String[]{base, value});
                }
            }
        }

        return data;
    }

    public static void main(String[] args) throws Exception {
        // Example: paste JSON input here as a string
        String input = """
        {
            "keys": {
                "n": 4,
                "k": 3
            },
            "1": {
                "base": "10",
                "value": "4"
            },
            "2": {
                "base": "2",
                "value": "111"
            },
            "3": {
                "base": "10",
                "value": "12"
            },
            "6": {
                "base": "4",
                "value": "213"
            }
        }
        """;

        Map<String, String[]> data = parseInput(input);

        int n = Integer.parseInt(data.get("n")[0]);
        int k = Integer.parseInt(data.get("k")[0]);

        List<Integer> xs = new ArrayList<>();
        List<BigInteger> ys = new ArrayList<>();

        // Collect first k points
        for (String key : data.keySet()) {
            if (key.equals("n") || key.equals("k")) continue;
            int x = Integer.parseInt(key);
            String[] vals = data.get(key);
            int base = Integer.parseInt(vals[0]);
            String value = vals[1];
            BigInteger y = decode(value, base);

            xs.add(x);
            ys.add(y);

            if (xs.size() == k) break; // only take k points
        }

        BigInteger c = lagrangeConstant(xs, ys);
        System.out.println("Constant term c = " + c);
    }
}
