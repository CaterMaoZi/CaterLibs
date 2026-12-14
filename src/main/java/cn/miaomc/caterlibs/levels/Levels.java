package cn.miaomc.caterlibs.levels;

import org.bukkit.entity.Player;
import java.util.List;
import java.util.function.Consumer;

/**
 * 供其他插件调用的接口。
 * <ul>
 *   <li>所有方法须在服务器主线程调用；</li>
 *   <li>玩家数据在进服后异步读取，未加载完成时查询方法返回默认值、修改方法不生效（可用 {@link #isLoaded} 判断）；</li>
 *   <li>只能操作当前子服上的在线玩家。</li>
 * </ul>
 */
public interface Levels {
    /** 玩家的通行证数据是否已加载完成。 */
    boolean isLoaded(Player p);

    /** 本子服是否为记录服（只统计、不提供菜单与领取）。 */
    boolean isRecorderServer();

    /** 本子服在 BungeeCord 中的名称。 */
    String getServerName();

    /** 当前赛季编号。 */
    int getSeasonId();

    int getLevel(Player p);

    /** 当前等级内的经验。 */
    long getExp(Player p);

    /** 本赛季累计经验。 */
    long getTotalExp(Player p);

    boolean isPremium(Player p);

    /** 玩家当前的最终经验倍率（全服 × 权限 × 高级通行证）。 */
    double getMultiplier(Player p);

    /**
     * 增加通行证经验。
     *
     * @param source         来源标识，会记录到经验日志（/cl log），例如 "myplugin:boss"
     * @param applyModifiers true 时计入经验倍率与每周上限
     * @return 实际增加的经验
     */
    long addExp(Player p, long amount, String source, boolean applyModifiers);

    int getCards(Player p);

    /** 增加（amount 为负数时扣除）补领卡，返回修改后的数量。 */
    int giveCards(Player p, int amount);

    /**
     * 推进 CUSTOM 类型任务（与 /cl trigger 相同），任务配置中用 keys 匹配。
     *
     * @return 被推进的任务数量（0 表示玩家今天/本周没有匹配的任务，或数据未加载）
     */
    int trigger(Player p, String key, long amount);

    /**
     * 推进任意内置类型的任务，可自定义行为上下文。
     * 适合自定义玩法插件把自己的行为接入现有任务类型，例如自定义采矿插件推进 BLOCK_BREAK：
     * <pre>
     * CaterLibs.levels().progress(player, TaskType.BLOCK_BREAK, ctx -> ctx.material = "DIAMOND_ORE", 1);
     * </pre>
     * 上下文默认已填好子服、世界、维度、游戏模式、手持物品、时间与权限，customize 只需改动需要的字段。
     *
     * @return 被推进的任务数量
     */
    int progress(Player p, TaskType type, Consumer<TaskContext> customize, long amount);

    /** 玩家今天（daily）或本周（weekly）可做的任务 id。 */
    List<String> getActiveTasks(Player p, String period);

    /** 任务当前进度（时长类为分钟），任务不存在时返回 -1。 */
    long getTaskProgress(Player p, String taskId);

    /** 任务是否已完成（不论是否已领取）。 */
    boolean isTaskCompleted(Player p, String taskId);

    /** 任务是否已完成但尚未领取。 */
    boolean isTaskClaimable(Player p, String taskId);

    /** 今天 / 本周的任务是否全部完成。 */
    boolean isAllCompleted(Player p, String period);

    /** 读取任意 %caterlevels_xxx% 变量的值（参数不带 % 与前缀，如 "level"、"cards"），未知变量返回 null。 */
    String placeholder(Player p, String key);
}
