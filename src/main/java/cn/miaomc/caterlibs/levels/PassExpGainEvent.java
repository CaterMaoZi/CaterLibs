package cn.miaomc.caterlibs.levels;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/** 玩家即将获得通行证经验（已计算倍率）。可修改数值或取消。 */
public final class PassExpGainEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final String source;
    private long amount;
    private boolean cancelled;

    public PassExpGainEvent(Player player, long amount, String source) {
        this.player = player;
        this.amount = amount;
        this.source = source;
    }

    public Player getPlayer() { return player; }
    public long getAmount() { return amount; }
    public void setAmount(long amount) { this.amount = Math.max(0, amount); }
    /** 来源，例如 task:daily_mine_1、admin、reward */
    public String getSource() { return source; }
    @Override public boolean isCancelled() { return cancelled; }
    @Override public void setCancelled(boolean cancel) { this.cancelled = cancel; }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
