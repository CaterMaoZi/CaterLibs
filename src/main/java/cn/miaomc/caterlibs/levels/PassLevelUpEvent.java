package cn.miaomc.caterlibs.levels;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/** 玩家通行证等级提升（一次获得大量经验连升多级时只触发一次）。 */
public final class PassLevelUpEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final int from, to;

    public PassLevelUpEvent(Player player, int from, int to) {
        this.player = player;
        this.from = from;
        this.to = to;
    }

    public Player getPlayer() { return player; }
    public int getFromLevel() { return from; }
    public int getToLevel() { return to; }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
