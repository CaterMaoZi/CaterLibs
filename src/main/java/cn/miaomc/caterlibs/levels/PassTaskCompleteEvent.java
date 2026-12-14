package cn.miaomc.caterlibs.levels;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/** 玩家完成一个每日/每周任务。 */
public final class PassTaskCompleteEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final String taskId;
    private final String category;

    public PassTaskCompleteEvent(Player player, String taskId, String category) {
        this.player = player;
        this.taskId = taskId;
        this.category = category;
    }

    public Player getPlayer() { return player; }
    public String getTaskId() { return taskId; }
    /** daily 或 weekly */
    public String getCategory() { return category; }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
