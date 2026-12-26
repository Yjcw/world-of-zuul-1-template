package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 表示游戏迷宫中的一个场景房间.
 *
 * <p>每个 {@code Room} 对象包含一段文字描述、按方向字母序维护的出口映射表，
 * 以及可存放任意数量 {@link Item} 物件的物品列表。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 2.1
 */
public class Room {
    /** 房间的简短文字描述（例如 “in a computing lab”）. */
    private final String description;
    /** 按方向名称字母顺序存储的出口映射表. */
    private final Map<String, Room> exits;
    /** 房间内存放的物品集合，支持任意数量物件. */
    private final List<Item> items;

    /**
     * 创建一个具有指定描述的房间实例.
     *
     * <p>新建房间默认不包含任何出口和物品，需通过 {@link #setExit(String, Room)}
     * 与 {@link #addItem(Item)} 进行配置。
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
        this.items = new ArrayList<>();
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
     * 向当前房间添加一件物品.
     *
     * @param item 待放入房间的 {@link Item} 对象，不可为 {@code null}.
     * @throws IllegalArgumentException 当 {@code item} 为 {@code null} 时抛出.
     */
    public void addItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Item must not be null.");
        }
        items.add(item);
    }

    /**
     * 按物品名称从当前房间移除并返回第一件匹配的物品（忽略大小写）.
     *
     * @param itemName 待移除的物品名称.
     * @return 被移除的 {@link Item} 实例；若房间中不存在该名称的物品则返回 {@code null}.
     */
    public Item removeItem(String itemName) {
        if (itemName == null || itemName.isBlank()) {
            return null;
        }
        Iterator<Item> iterator = items.iterator();
        while (iterator.hasNext()) {
            Item item = iterator.next();
            if (item.getName().equalsIgnoreCase(itemName)) {
                iterator.remove();
                return item;
            }
        }
        return null;
    }

    /**
     * 按物品名称查找当前房间中的物品（不移除，忽略大小写）.
     *
     * @param itemName 待查找的物品名称.
     * @return 匹配的 {@link Item} 实例；若不存在则返回 {@code null}.
     */
    public Item getItem(String itemName) {
        if (itemName == null || itemName.isBlank()) {
            return null;
        }
        for (Item item : items) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 获取当前房间内全部物品的不可变列表视图.
     *
     * @return 包含房间内全部 {@link Item} 的不可变列表.
     */
    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * 计算当前房间内所有物品的总重量.
     *
     * @return 房间内全部物品重量之和；无物品时返回 {@code 0}.
     */
    public int getTotalItemWeight() {
        int totalWeight = 0;
        for (Item item : items) {
            totalWeight += item.getWeight();
        }
        return totalWeight;
    }

    /**
     * 生成当前房间内全部物品的格式化文字描述.
     *
     * @return 若无物品则返回 {@code "Items (total weight: 0): none"}，否则列出全部物品及其总重量.
     */
    public String getItemsDescription() {
        if (items.isEmpty()) {
            return "Items (total weight: 0): none";
        }
        StringBuilder builder = new StringBuilder("Items (total weight: ")
                .append(getTotalItemWeight())
                .append("):");
        for (Item item : items) {
            builder.append("\n  - ").append(item);
        }
        return builder.toString();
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
     * 获取包含当前位置说明、可用出口列表以及房间内全部物品的完整描述.
     *
     * @return 格式化的多行房间描述字符串，便于直接向玩家展示.
     */
    public String getLongDescription() {
        return "You are " + description + ".\n" + getExitString() + "\n" + getItemsDescription();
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

    /**
     * 玩家进入当前房间时执行的领域行为钩子方法.
     *
     * <p>普通房间默认将玩家移动至当前房间并压入访问历史栈；
     * 子类（如 {@link TransporterRoom}）可重写本方法以实现随机传送等多态行为，
     * 使 {@link Game#enterRoom(Room)} 无需进行具体类型判断。
     *
     * @param game 当前运行的游戏上下文对象，不可为 {@code null}.
     * @return 玩家最终停留的目标 {@link Room} 实例（普通房间返回 {@code this}）.
     * @throws IllegalArgumentException 当 {@code game} 为 {@code null} 时抛出.
     */
    public Room onEnter(Game game) {
        if (game == null) {
            throw new IllegalArgumentException("Game must not be null.");
        }
        game.getPlayer().moveTo(this);
        return this;
    }
}
