package cn.edu.whut.sept.zuul;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/**
 * 表示游戏迷宫中的一个场景房间.
 *
 * <p>每个 {@code Room} 对象包含一段文字描述以及按方向字母序维护的出口映射表，
 * 出口通过方向名称（如 {@code east}、{@code north}、{@code south}、{@code west}）索引至相邻房间。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 2.0
 */
public class Room {
    /** 房间的简短文字描述（例如 “in a computing lab”）. */
    private final String description;
    /** 按方向名称字母顺序存储的出口映射表. */
    private final Map<String, Room> exits;

    /**
     * 创建一个具有指定描述的房间实例.
     *
     * <p>新建房间默认不包含任何出口，需通过 {@link #setExit(String, Room)} 建立连接。
     *
     * @param description 房间的文字描述信息，不可为 {@code null} 或空白.
     * @throws IllegalArgumentException 当 {@code description} 为 {@code null} 或空白时抛出.
     */
    public Room(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Room description must not be null or blank.");
        }
        this.description = description;
        this.exits = new TreeMap<>();
    }

    /**
     * 为当前房间在指定方向上设置通往相邻房间的出口.
     *
     * @param direction 出口方向名称，不可为 {@code null} 或空白.
     * @param neighbor  该方向连接的目标相邻房间对象，不可为 {@code null}.
     * @throws IllegalArgumentException 当方向为空白或相邻房间为 {@code null} 时抛出.
     */
    public void setExit(String direction, Room neighbor) {
        if (direction == null || direction.isBlank()) {
            throw new IllegalArgumentException("Exit direction must not be null or blank.");
        }
        if (neighbor == null) {
            throw new IllegalArgumentException("Neighbor room must not be null.");
        }
        exits.put(direction, neighbor);
    }

    /**
     * 获取房间的简短描述文本.
     *
     * @return 构造房间时传入的简短描述字符串.
     */
    public String getShortDescription() {
        return description;
    }

    /**
     * 获取包含当前位置说明与按字母序排列的可用出口列表的完整房间描述.
     *
     * @return 格式化的多行房间描述字符串，便于直接向玩家展示.
     */
    public String getLongDescription() {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 使用 {@link StringBuilder} 按字母顺序拼接当前房间所有可用出口方向的字符串表示.
     *
     * @return 形如 {@code "Exits: east south west"} 的出口列表描述.
     */
    public String getExitString() {
        StringBuilder builder = new StringBuilder("Exits:");
        for (String exit : exits.keySet()) {
            builder.append(' ').append(exit);
        }
        return builder.toString();
    }

    /**
     * 根据给定方向查找对应的相邻房间.
     *
     * @param direction 玩家希望前往的方向名称.
     * @return 该方向对应的相邻 {@link Room} 对象；若该方向不存在出口则返回 {@code null}.
     */
    public Room getExit(String direction) {
        if (direction == null) {
            return null;
        }
        return exits.get(direction);
    }

    /**
     * 获取当前房间所有出口的不可变映射视图.
     *
     * @return 按方向字母序排列的不可变出口映射表.
     */
    public Map<String, Room> getExits() {
        return Collections.unmodifiableMap(exits);
    }
}
