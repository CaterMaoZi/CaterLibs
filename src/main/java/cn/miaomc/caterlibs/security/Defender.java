package cn.miaomc.caterlibs.security;

import java.util.OptionalDouble;
import java.util.UUID;
import java.util.concurrent.CompletionStage;

/** 通过 Sworder 已有的只读连接查询代理端信誉。结果为空表示未知或已过期。 */
public interface Defender {
    CompletionStage<OptionalDouble> reputation(UUID player);
}
