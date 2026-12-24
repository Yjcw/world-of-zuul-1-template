package cn.edu.whut.sept.zuul;

import java.util.HashMap;
import java.util.Set;

/**
 * 表示游戏迷宫中的一个场景房间.
 *
 * <p>每个 {@code Room} 对象包含一段文字描述以及指向相邻房间的出口映射表，
 * 出口通过方向名称（如 {@code north}、{@code east}、{@code south}、{@code west}）进行索引。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Room {
    /** 房间的简短文字描述（例如 “in a computing lab”）. */
    private String description;
    /** 房间各方向出口到相邻房间的映射表. */
    private HashMap<String, Room> exits;

    /**
     * 创建一个具有指定描述的房间实例.
     *
     * <p>新建房间默认不包含任何出口，需要通过 {@link #setExit(String, Room)} 逐一建立连接。
     *
     * @param description 房间的文字描述信息.
     */
    public Room(String description) {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 为当前房间在指定方向上设置通往相邻房间的出口.
     *
     * @param direction 出口方向名称（例如 {@code "north"}、{@code "east"}）.
     * @param neighbor  该方向连接的目标相邻房间对象.
     */
    public void setExit(String direction, Room neighbor) {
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
     * 获取包含当前位置说明与可用出口列表的完整房间描述.
     *
     * @return 格式化的多行房间描述字符串，便于直接向玩家展示.
     */
    public String getLongDescription() {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 拼接当前房间所有可用出口方向的字符串表示.
     *
     * @return 形如 {@code "Exits: north west"} 的出口列表描述.
     */
    private String getExitString() {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        // 遍历所有出口键并依次追加到返回文本
        for (String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 根据给定方向查找对应的相邻房间.
     *
     * @param direction 玩家希望前往的方向名称.
     * @return 该方向对应的相邻 {@link Room} 对象；若该方向不存在出口则返回 {@code null}.
     */
    public Room getExit(String direction) {
        return exits.get(direction);
    }
}
