package cn.miaomc.caterlibs.diting;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Fired (main thread) before Diting executes a punishment action. Cancel to prevent it - e.g. an arena plugin can
 * veto bans during a tournament and handle them itself.
 */
public final class DitingPunishEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final String action;
    private final String scope;
    private final double score;
    private final String reason;
    private boolean cancelled;

    public DitingPunishEvent(Player player, String action, String scope, double score, String reason) {
        this.player = player;
        this.action = action;
        this.scope = scope;
        this.score = score;
        this.reason = reason;
    }

    public Player getPlayer() { return player; }
    /** alert / warn / kick / caterbans / caterbans-cban / command */
    public String getAction() { return action; }
    /** Category display name or "综合". */
    public String getScope() { return scope; }
    public double getScore() { return score; }
    public String getReason() { return reason; }

    @Override
    public boolean isCancelled() { return cancelled; }

    @Override
    public void setCancelled(boolean c) { cancelled = c; }

    @Override
    public HandlerList getHandlers() { return HANDLERS; }

    public static HandlerList getHandlerList() { return HANDLERS; }
}
