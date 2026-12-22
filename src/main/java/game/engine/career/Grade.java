package game.engine.career;

/** Case grades: S = 100 only; A = 90-99; B = 70-89; C = 50-69; D = 0-49. */
public enum Grade {
    S, A, B, C, D;

    public static Grade fromScore(int score, boolean perfect) {
        int s = Math.max(0, Math.min(100, score));
        if (s >= 100) return perfect ? S : A;
        if (s >= 90) return A;
        if (s >= 70) return B;
        if (s >= 50) return C;
        return D;
    }

    public static Grade parse(String value) {
        if (value == null) return null;
        return switch (value.trim().toUpperCase()) {
            case "S" -> S;
            case "A" -> A;
            case "B" -> B;
            case "C" -> C;
            case "D" -> D;
            default -> null;
        };
    }
}
