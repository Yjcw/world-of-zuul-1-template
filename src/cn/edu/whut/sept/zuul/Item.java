package cn.edu.whut.sept.zuul;

import java.util.Objects;

/**
 * 表示游戏房间或玩家背包中的物品实体类.
 *
 * <p>每件物品包含唯一标识名称、详细文字描述、非负重量值以及是否允许被玩家拾取的标记。
 * 物品对象本身设计为不可变（Immutable）值对象，便于在房间与玩家背包之间安全转移。
 *
 * @author World-of-Zuul Contributors
 * @version 1.0
 */
public class Item {
    /** 物品名称（用于命令交互，如 {@code "key"}、{@code "cookie"}）. */
    private final String name;
    /** 物品的文字描述信息. */
    private final String description;
    /** 物品的重量值（单位：自定义负重单位，保证非负）. */
    private final int weight;
    /** 标记该物品是否可被玩家拾取携带. */
    private final boolean canBePickedUp;

    /**
     * 构造一件默认可被拾取的物品对象.
     *
     * @param name        物品名称，不可为 {@code null} 或空白.
     * @param description 物品描述，不可为 {@code null} 或空白.
     * @param weight      物品重量，必须大于等于 0.
     * @throws IllegalArgumentException 当名称/描述为空白或重量为负数时抛出.
     */
    public Item(String name, String description, int weight) {
        this(name, description, weight, true);
    }

    /**
     * 构造一件指定全部属性的物品对象.
     *
     * @param name          物品名称，不可为 {@code null} 或空白.
     * @param description   物品描述，不可为 {@code null} 或空白.
     * @param weight        物品重量，必须大于等于 0.
     * @param canBePickedUp 是否允许玩家拾取携带该物品.
     * @throws IllegalArgumentException 当名称/描述为空白或重量为负数时抛出.
     */
    public Item(String name, String description, int weight, boolean canBePickedUp) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name must not be null or blank.");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Item description must not be null or blank.");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("Item weight must be non-negative.");
        }
        this.name = name;
        this.description = description;
        this.weight = weight;
        this.canBePickedUp = canBePickedUp;
    }

    /**
     * 获取物品名称.
     *
     * @return 物品名称字符串.
     */
    public String getName() {
        return name;
    }

    /**
     * 获取物品详细描述.
     *
     * @return 物品描述文本.
     */
    public String getDescription() {
        return description;
    }

    /**
     * 获取物品重量值.
     *
     * @return 物品重量整数值.
     */
    public int getWeight() {
        return weight;
    }

    /**
     * 判断该物品是否允许玩家拾取.
     *
     * @return 可拾取返回 {@code true}，不可移动的重物返回 {@code false}.
     */
    public boolean canBePickedUp() {
        return canBePickedUp;
    }

    /**
     * 返回便于向玩家展示的物品摘要字符串.
     *
     * @return 包含名称、描述、重量及（若不可拾取）固定标记的格式化字符串.
     */
    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append(name)
                .append(" (")
                .append(description)
                .append(", weight: ")
                .append(weight);
        if (!canBePickedUp) {
            builder.append(", immovable");
        }
        builder.append(')');
        return builder.toString();
    }

    /**
     * 比较两件物品是否在名称、描述、重量及可拾取属性上完全一致.
     *
     * @param obj 待比较的对象.
     * @return 属性全部一致时返回 {@code true}，否则返回 {@code false}.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Item)) {
            return false;
        }
        Item other = (Item) obj;
        return weight == other.weight
                && canBePickedUp == other.canBePickedUp
                && Objects.equals(name, other.name)
                && Objects.equals(description, other.description);
    }

    /**
     * 计算物品对象的哈希码.
     *
     * @return 基于物品全部核心属性生成的哈希值.
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, description, weight, canBePickedUp);
    }
}
