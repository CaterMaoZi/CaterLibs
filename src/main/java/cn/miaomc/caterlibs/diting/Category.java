package cn.miaomc.caterlibs.diting;

/** Check categories. Each has its own suspicion score and its own punishment ladder entry in punishments.yml. */
public enum Category {
    COMBAT("战斗", "combat"),
    AIM("瞄准", "aim"),
    CLICK("点击", "click"),
    MOVEMENT("移动", "movement"),
    WORLD("建筑/挖掘", "world"),
    PACKET("数据包", "packet"),
    INVENTORY("背包", "inventory"),
    DECOY("假人诱导", "decoy"),
    MODEL("AI 模型", "model"),
    CLIENT("客户端", "client");

    public final String display;
    public final String key;

    Category(String display, String key) {
        this.display = display;
        this.key = key;
    }

    public static Category byKey(String k) {
        for (Category c : values()) if (c.key.equalsIgnoreCase(k) || c.name().equalsIgnoreCase(k)) return c;
        return null;
    }
}
