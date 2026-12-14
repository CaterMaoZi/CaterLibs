package cn.miaomc.caterlibs.levels;

import java.util.function.Predicate;

/** 一次行为的上下文，由 Paper 监听器填充；字段为空表示该行为不涉及。 */
public final class TaskContext {
    public String server;
    public String world;
    /** NORMAL / NETHER / THE_END */
    public String dimension;
    public String gamemode;
    /** 方块、物品名（XMaterial 现代名称） */
    public String material;
    /** 生物类型（XEntityType 名称） */
    public String entity;
    /** 主手物品 */
    public String hand;
    /** COMMAND 类型的完整指令（带 /） */
    public String command;
    /** CUSTOM 类型的触发键 */
    public String key;
    /** 当日分钟数 0-1439，-1 表示不检查 */
    public int minuteOfDay = -1;
    /** 已完成任务所属分类，供 TASK_COMPLETE 使用 */
    public String category;
    public Predicate<String> permission = p -> true;
}
