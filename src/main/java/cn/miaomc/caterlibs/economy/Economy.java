package cn.miaomc.caterlibs.economy;

import java.util.UUID;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * 供其他插件调用的公开接口。所有金额都是货币的最小单位（decimals=2 时 1 元 = 100）。
 *
 * <p>读余额优先用 {@link #cached}：只读内存，不碰数据库，适合在主线程频繁调用。加钱、扣钱返回
 * CompletableFuture，在存储线程完成；回调里需要操作 Bukkit 时自己切回主线程。
 */
public interface Economy {
    /** 经济服务已启动，且这种货币存在、它的存储可用。 */
    boolean ready(String currency);

    /** 货币定义；不存在返回 null。可以写 id、显示名或别名。 */
    CurrencyDef currency(String currency);

    /** 缓存中的余额（在线玩家进服时加载）；未加载或货币不可用返回 null。 */
    Long cached(UUID uuid, String currency);

    /** 余额：有缓存直接返回，否则查数据库。 */
    CompletableFuture<Long> balance(UUID uuid, String name, String currency);

    /** 加钱。actor 写进流水，用来说明来源（如 "myplugin:quest"）。 */
    CompletableFuture<Change> deposit(UUID uuid, String name, String currency, long amount, String actor);

    /** 扣钱；余额不足时返回 status=INSUFFICIENT，不会扣成负数。 */
    CompletableFuture<Change> withdraw(UUID uuid, String name, String currency, long amount, String actor);

    /** 按货币的 format 显示金额（带颜色代码 &）。 */
    String format(String currency, long amount);

    /** In-game bank operations. Repeating an idempotency key returns the recorded change. */
    CompletableFuture<Change> transfer(UUID from, String fromName, UUID to, String toName,
            String currency, long credit, long fee, String actor, String idem);
    CompletableFuture<Change> transferAll(UUID from, String fromName, UUID to, String toName,
            String currency, String actor, String idem);
    CompletableFuture<Change> deposit(UUID uuid, String name, String currency, long amount, String actor, String idem);
    CompletableFuture<Change> withdraw(UUID uuid, String name, String currency, long amount, String actor, String idem);
    CompletableFuture<Optional<Long>> appliedAmount(String currency, String idem);

    /** Durable operation IDs are independent of the bank's idempotency keys. */
    CompletableFuture<Operation.Binding> operationBinding(String currency);
    CompletableFuture<Operation.Receipt> operate(Operation.Request request, String name, String actor);
    /** Null means unknown; callers must retain the pending operation. */
    CompletableFuture<Operation.Receipt> queryOperation(String currency, Operation.Binding binding, String id);
}
