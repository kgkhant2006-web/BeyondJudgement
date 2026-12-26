package game.engine.progression;

import game.content.CaseDefinition;
import game.content.CaseRegistry;
import game.engine.career.Rank;

import java.util.Set;

/**
 * Case unlock rules (pure): cases are grouped three per rank, and every case that belongs to the
 * detective's current rank (or an earlier rank) is available at the same time. There is no
 * case-by-case order inside a rank. Availability of the story file is reported separately.
 */
public final class CaseUnlockSystem {
    /** Number of case files that share one rank tier. */
    public static final int CASES_PER_RANK = 3;

    private CaseUnlockSystem() {}

    public record UnlockState(boolean open, boolean locked, boolean comingSoon, String reason) { }

    /** Zero-based rank tier a case belongs to: 1-3 -> 0 (ROOKIE), 4-6 -> 1 (DETECTIVE), ... */
    public static int rankTier(CaseDefinition def) {
        if (def == null || def.number <= 0) return 0;
        return (def.number - 1) / CASES_PER_RANK;
    }

    /** Zero-based rank tier the detective has reached from the number of distinct closed cases. */
    public static int playerTier(Set<String> completedCodes) {
        int completed = completedCodes == null ? 0 : completedCodes.size();
        return Math.min(Rank.values().length - 1, Math.max(0, completed) / CASES_PER_RANK);
    }

    public static UnlockState state(CaseDefinition def, Set<String> completedCodes) {
        if (def == null) return new UnlockState(false, true, false, "Unknown case.");

        int caseTier = rankTier(def);
        int playerTier = playerTier(completedCodes);

        // 1. Rank check: all three cases of the current rank open together once that rank is reached.
        if (caseTier > playerTier && !allReleasedEarlierCasesClosed(def, completedCodes)) {
            Rank required = Rank.values()[Math.min(caseTier, Rank.values().length - 1)];
            int completed = completedCodes == null ? 0 : completedCodes.size();
            int needed = Math.max(1, required.minCompleted - completed);
            if (def.available) {
                long open = releasedBefore(def).filter(c -> completedCodes == null || !completedCodes.contains(c.id)).count();
                if (open > 0) needed = (int) Math.min(needed, open);
            }
            return new UnlockState(false, true, false,
                    "Reach " + required.displayName + " rank (" + needed + " more closed "
                            + (needed == 1 ? "case" : "cases") + ") to unlock this file.");
        }

        // 2. Story availability
        if (!def.available) {
            return new UnlockState(false, false, true, "A new case is on its way. Stay tuned!");
        }
        return new UnlockState(true, false, false, "");
    }

    private static java.util.stream.Stream<CaseDefinition> releasedBefore(CaseDefinition def) {
        return CaseRegistry.get().all().stream().filter(c -> c.available && c.number < def.number);
    }

    /**
     * While some earlier case files are still unreleased, a released case cannot ask for more closed cases than
     * can actually be closed: it opens once every released earlier case is closed. When the missing files are
     * released, the normal rank rule applies again by itself.
     */
    private static boolean allReleasedEarlierCasesClosed(CaseDefinition def, Set<String> completedCodes) {
        if (!def.available || completedCodes == null) return false;
        java.util.List<CaseDefinition> earlier = releasedBefore(def).toList();
        return earlier.size() < rankTier(def) * CASES_PER_RANK && !earlier.isEmpty()
                && earlier.stream().allMatch(c -> completedCodes.contains(c.id));
    }

    public static boolean isUnlocked(CaseDefinition def, Set<String> completedCodes) {
        return state(def, completedCodes).open();
    }
}
