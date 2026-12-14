package cn.miaomc.caterlibs.levels;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/** 玩家在大厅领取了一个任务的奖励（自动发放模式下在任务完成时触发）。 */
public final class PassTaskClaimEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final String taskId;
    private final String category;
    private final long exp;
    private final int times;

    public PassTaskClaimEvent(Player player, String taskId, String category, long exp, int times) {
        this.player = player;
        this.taskId = taskId;
        this.category = category;
        this.exp = exp;
        this.times = times;
    }

    public Player getPlayer() { return player; }
    public String getTaskId() { return taskId; }
    /** daily 或 weekly */
    public String getCategory() { return category; }
    /** 领取的经验（已按完成时倍率计算，未计每周上限） */
    public long getExp() { return exp; }
    /** 本次领取的完成次数（可重复任务可能大于 1） */
    public int getTimes() { return times; }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
