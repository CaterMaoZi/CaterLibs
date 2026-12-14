package cn.miaomc.caterlibs.bans;

import org.bukkit.entity.Player;

/** Register with Bukkit's ServicesManager. All callbacks are synchronous on the main thread. */
public interface ReportArenaProvider {
    /** Unique per round, including for arenas sharing a world. Null denies observation. */
    String matchId(Player target);

    /** Called while the observer is hidden. Grant one-way visibility, never join a team.
     * Return false to decline. CaterBans owns teleport and game-mode restoration. */
    boolean enter(Player observer, Player target, String matchId);

    /** Undo temporary membership/visibility even after a partially failed enter. */
    void leave(Player observer, boolean disconnecting);
}
