import java.io.*;
import java.util.*;
import java.util.regex.*;

public class Main {
    // Convert string in base 'b' to decimal
    static long baseToDecimal(String value, int base) {
        long result = 0;
        for (char c : value.toCharArray()) {
            int digit;
            if (c >= '0' && c <= '9') digit = c - '0';
            else if (c >= 'a' && c <= 'z') digit = c - 'a' + 10;
            else if (c >= 'A' && c <= 'Z') digit = c - 'A' + 10;
            else continue;
            result = result * base + digit;
        }
        return result;
    }

    public static void main(String[] args) throws Exception {
        StringBuilder json = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader("input.json"))) {
            String line;
            while ((line = br.readLine()) != null) json.append(line);
        }

        // Extract k
        Pattern kPattern = Pattern.compile("\"k\"\\s*:\\s*(\\d+)");
        Matcher kMatcher = kPattern.matcher(json);
        int k = 0;
        if (kMatcher.find()) k = Integer.parseInt(kMatcher.group(1));

        // Extract roots
        List<Long> roots = new ArrayList<>();
        for (int i = 1; i <= k; i++) {
            Pattern rootPattern = Pattern.compile("\"" + i + "\"\\s*:\\s*\\{[^}]*\"base\"\\s*:\\s*\"(\\d+)\"[^}]*\"value\"\\s*:\\s*\"([^\"]+)\"");
            Matcher rootMatcher = rootPattern.matcher(json);
            if (rootMatcher.find()) {
                int base = Integer.parseInt(rootMatcher.group(1));
                String value = rootMatcher.group(2).replaceAll("\\s+", "");
                roots.add(baseToDecimal(value, base));
            }
        }

        // Calculate coefficients using Vieta's formula
        long[] coeffs = new long[k + 1];
        coeffs[0] = 1;
        for (int i = 0; i < k; ++i) {
            for (int j = i + 1; j > 0; --j) {
                coeffs[j] -= roots.get(i) * coeffs[j - 1];
            }
        }

        System.out.println("Polynomial coefficients (highest degree first):");
        for (int i = 0; i <= k; ++i) {
            System.out.print(coeffs[i] + " ");
        }
        System.out.println();
    }
}