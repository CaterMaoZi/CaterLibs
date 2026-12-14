package cn.miaomc.caterlibs.bans;

import org.bukkit.entity.Player;

/** Main thread. Requests a private manual review, never a punishment. */
public interface Reports {
    /** True when sent to the proxy, not a receipt from a moderator. */
    boolean notifyCheat(Player target, String reason);
    /** Includes the arrival and return phases of a report visit. */
    boolean isObserving(Player player);
}
