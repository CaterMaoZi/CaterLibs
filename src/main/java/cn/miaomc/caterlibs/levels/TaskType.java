package cn.miaomc.caterlibs.levels;

import java.util.Locale;

/** 内置任务类型。scale 为进度内部单位换算（时长类任务配置写分钟，内部按秒累计）。 */
public enum TaskType {
    // ---- 在线（BungeeCord 计时，单机模式由 Paper 计时） ----
    ONLINE_TIME(60, Mode.ADD, "全服在线时长（分钟）"),
    SERVER_TIME(60, Mode.ADD, "指定子服在线时长（分钟），配合 servers"),
    SURVIVE_TIME(60, Mode.ADD, "不死亡连续在线（分钟），死亡清零"),
    SERVER_JOIN(1, Mode.ADD, "进入（指定）子服次数"),
    LOGIN(1, Mode.ADD, "登录（每周期首次进服计 1）"),
    // ---- 方块 ----
    BLOCK_BREAK(1, Mode.ADD, "破坏方块，可用 materials 指定方块"),
    BLOCK_PLACE(1, Mode.ADD, "放置方块"),
    HARVEST(1, Mode.ADD, "收获成熟作物"),
    // ---- 战斗 ----
    KILL_PLAYER(1, Mode.ADD, "击败玩家"),
    KILL_MOB(1, Mode.ADD, "击杀生物，可用 entities 指定"),
    KILL_STREAK(1, Mode.MAX, "单次生命内最高连杀"),
    DAMAGE_DEAL(1, Mode.ADD, "造成伤害（点）"),
    DEATH(1, Mode.ADD, "死亡次数"),
    SHOOT_BOW(1, Mode.ADD, "拉弓射箭"),
    // ---- 生活 ----
    FISH(1, Mode.ADD, "钓鱼，可用 materials 指定钓到的物品"),
    CRAFT(1, Mode.ADD, "合成物品"),
    SMELT(1, Mode.ADD, "从熔炉取出冶炼产物"),
    ENCHANT(1, Mode.ADD, "附魔物品"),
    BREED(1, Mode.ADD, "繁殖动物（1.10+）"),
    TAME(1, Mode.ADD, "驯服动物"),
    SHEAR(1, Mode.ADD, "剪羊毛等"),
    CONSUME(1, Mode.ADD, "吃/喝物品"),
    TRADE(1, Mode.ADD, "与村民交易"),
    // ---- 行为 ----
    WALK(1, Mode.ADD, "步行距离（格）"),
    SWIM(1, Mode.ADD, "游泳距离（格）"),
    FLY(1, Mode.ADD, "飞行/滑翔距离（格）"),
    RIDE(1, Mode.ADD, "骑乘距离（格）"),
    CHAT(1, Mode.ADD, "聊天次数"),
    COMMAND(1, Mode.ADD, "执行指令，配合 commands 前缀"),
    PICKUP(1, Mode.ADD, "拾取物品"),
    EXP_GAIN(1, Mode.ADD, "获得原版经验点"),
    LEVEL_GAIN(1, Mode.ADD, "原版等级提升次数"),
    // ---- 扩展 ----
    PLACEHOLDER(1, Mode.SET, "PAPI 变量数值达到目标"),
    CUSTOM(1, Mode.ADD, "外部触发：/cl trigger <玩家> <key> [数量]"),
    TASK_COMPLETE(1, Mode.ADD, "完成其他任务的数量");

    public enum Mode { ADD, MAX, SET }

    public final int scale;
    public final Mode mode;
    public final String description;

    TaskType(int scale, Mode mode, String description) {
        this.scale = scale;
        this.mode = mode;
        this.description = description;
    }

    public boolean isTime() {
        return scale > 1;
    }

    public static TaskType of(String s) {
        return valueOf(s.trim().toUpperCase(Locale.ROOT).replace('-', '_'));
    }
}
