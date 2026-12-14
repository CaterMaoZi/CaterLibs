package cn.miaomc.caterlibs.diting;

import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * What a game plugin knows about its own arena and Diting cannot read from the world: trap zones, kill zones, a void
 * line, checkpoints. Register one with {@link Diting#addSetbackAdvisor}; Diting asks it on the thread that owns the
 * player (the main thread, or the player's region thread on Folia) every time a check wants to rubber-band that player.
 *
 * <p>Every method has a default, so implement only what the game needs. All registered advisors are asked and every one
 * of them must agree. An advisor that throws is logged once and then counts as agreeing - a broken integration must
 * never switch the anticheat off, and never rubber-band anybody into a place nobody vouched for either: Diting's own
 * checks of the target (free of blocks, something to stand on, no lava / fire / cactus, no block changing nearby) are
 * applied before any advisor is asked and cannot be overridden.</p>
 *
 * <pre>
 * CaterLibs.diting().addSetbackAdvisor(this, new SetbackAdvisor() {
 *     public boolean allowSetback(Player p, String checkId, Location current) {
 *         return !arena.inActiveTrap(current);          // a trap is throwing this player around: leave them alone
 *     }
 *     public boolean safeTarget(Player p, Location target) {
 *         return !arena.inAnyTrapOrKillZone(target);    // never pull anybody into a trap box
 *     }
 *     public Location fallback(Player p, String checkId, double severity) {
 *         return severity &gt;= 1.5 ? arena.checkpoint(p) : null;   // only for blatant moves
 *     }
 * });
 * </pre>
 */
public interface SetbackAdvisor {
    /**
     * May Diting rubber-band this player now? Return false while the game itself is moving the player or is about to
     * (an active trap, a launch pad, a cutscene). The violation is still recorded and punished; only the pull-back is
     * left out, and a {@link DitingSetbackEvent} with result {@code VETOED} is fired.
     * @param checkId the check that asks, or {@code "hold"} for the follow-up of an earlier setback
     * @param current where the client says it is
     */
    default boolean allowSetback(Player player, String checkId, Location current) {
        return true;
    }

    /**
     * Is this a place a player may be put back to? Called for each candidate, newest first, after Diting's own checks
     * of it passed. Return false for anything inside a trap, a kill zone or below the death line.
     */
    default boolean safeTarget(Player player, Location target) {
        return true;
    }

    /**
     * Where to put the player when no remembered position is usable (null: nowhere - Diting then does not teleport at
     * all and fires {@code UNAVAILABLE}). Must be in the player's current world.
     */
    default Location fallback(Player player) {
        return null;
    }

    /**
     * {@link #fallback(Player)} with what triggered it, for games that only send a player back to a checkpoint for a
     * blatant move. Diting calls this one.
     * @param severity size of the violation in blocks, NaN when the check has no distance to report
     */
    default Location fallback(Player player, String checkId, double severity) {
        return fallback(player);
    }
}
