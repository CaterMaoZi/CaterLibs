package cn.miaomc.caterlibs.levels;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.ArrayList;
import java.util.List;

/** 即将发放某等级的通行证奖励。可修改奖励行或取消（取消后该等级视为已领取）。 */
public final class PassRewardEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final int level;
    private final boolean premium;
    private final List<String> rewards;
    private boolean cancelled;

    public PassRewardEvent(Player player, int level, boolean premium, List<String> rewards) {
        this.player = player;
        this.level = level;
        this.premium = premium;
        this.rewards = new ArrayList<>(rewards);
    }

    public Player getPlayer() { return player; }
    public int getLevel() { return level; }
    public boolean isPremiumTrack() { return premium; }
    public List<String> getRewards() { return rewards; }
    @Override public boolean isCancelled() { return cancelled; }
    @Override public void setCancelled(boolean cancel) { this.cancelled = cancel; }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
