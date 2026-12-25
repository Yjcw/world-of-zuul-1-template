package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

/**
 * 游戏玩家实体类.
 *
 * <p>封装玩家的基本身份信息、当前所在房间、基于栈结构（{@link Deque}）的房间访问历史，
 * 以及带最大负重上限控制的随身物品背包系统。
 *
 * @author World-of-Zuul Contributors
 * @version 1.2
 */
public class Player {
    /** 玩家默认名称常量. */
    public static final String DEFAULT_NAME = "Adventurer";
    /** 玩家默认最大负重上限常量. */
    public static final int DEFAULT_MAX_WEIGHT = 10;

    /** 玩家姓名. */
    private final String name;
    /** 玩家当前所在的房间对象. */
    private Room currentRoom;
    /** 记录玩家移动轨迹的历史房间栈（栈顶为最近离开的上一个房间）. */
    private final Deque<Room> roomHistory;
    /** 玩家随身携带的物品列表. */
    private final List<Item> carriedItems;
    /** 玩家允许携带的物品总重量上限. */
    private int maxWeight;

    /**
     * 使用默认名称、默认负重上限和初始房间构造玩家对象.
     *
     * @param startingRoom 玩家进入游戏时所处的起始房间.
     * @throws IllegalArgumentException 当 {@code startingRoom} 为 {@code null} 时抛出.
     */
    public Player(Room startingRoom) {
        this(DEFAULT_NAME, startingRoom, DEFAULT_MAX_WEIGHT);
    }

    /**
     * 使用指定姓名、默认负重上限和初始房间构造玩家对象.
     *
     * @param name         玩家姓名，不可为 {@code null} 或空白字符串.
     * @param startingRoom 玩家进入游戏时所处的起始房间，不可为 {@code null}.
     * @throws IllegalArgumentException 当 {@code name} 为空或 {@code startingRoom} 为 {@code null} 时抛出.
     */
    public Player(String name, Room startingRoom) {
        this(name, startingRoom, DEFAULT_MAX_WEIGHT);
    }

    /**
     * 使用指定姓名、初始房间和最大负重上限构造玩家对象.
     *
     * @param name         玩家姓名，不可为 {@code null} 或空白字符串.
     * @param startingRoom 玩家进入游戏时所处的起始房间，不可为 {@code null}.
     * @param maxWeight    玩家最大负重上限，必须大于 0.
     * @throws IllegalArgumentException 当姓名空白、起始房间为空或最大负重不大于 0 时抛出.
     */
    public Player(String name, Room startingRoom, int maxWeight) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name must not be null or blank.");
        }
        if (startingRoom == null) {
            throw new IllegalArgumentException("Starting room must not be null.");
        }
        if (maxWeight <= 0) {
            throw new IllegalArgumentException("Max weight must be positive.");
        }
        this.name = name;
        this.currentRoom = startingRoom;
        this.maxWeight = maxWeight;
        this.roomHistory = new ArrayDeque<>();
        this.carriedItems = new ArrayList<>();
    }

    /**
     * 获取玩家姓名.
     *
     * @return 玩家姓名字符串.
     */
    public String getName() {
        return name;
    }

    /**
     * 获取玩家当前所处的房间对象.
     *
     * @return 当前所在的 {@link Room} 实例.
     */
    public Room getCurrentRoom() {
        return currentRoom;
    }

    /**
     * 直接设置玩家当前所处的房间，不向历史路径栈压入记录.
     *
     * <p>适用于随机传送等特殊场景；常规移动请优先使用 {@link #moveTo(Room)}。
     *
     * @param nextRoom 目标房间对象，不可为 {@code null}.
     * @throws IllegalArgumentException 当 {@code nextRoom} 为 {@code null} 时抛出.
     */
    public void setCurrentRoom(Room nextRoom) {
        if (nextRoom == null) {
            throw new IllegalArgumentException("Target room must not be null.");
        }
        this.currentRoom = nextRoom;
    }

    /**
     * 将玩家移动到指定目标房间，并将离开前的当前房间压入访问历史栈.
     *
     * @param nextRoom 目标房间对象，不可为 {@code null}.
     * @throws IllegalArgumentException 当 {@code nextRoom} 为 {@code null} 时抛出.
     */
    public void moveTo(Room nextRoom) {
        if (nextRoom == null) {
            throw new IllegalArgumentException("Target room must not be null.");
        }
        roomHistory.push(this.currentRoom);
        this.currentRoom = nextRoom;
    }

    /**
     * 判断玩家是否还可以继续回退到上一个访问过的房间.
     *
     * @return 若历史栈非空则返回 {@code true}，否则返回 {@code false}.
     */
    public boolean canGoBack() {
        return !roomHistory.isEmpty();
    }

    /**
     * 从访问历史栈弹出上一个房间并将玩家退回该房间.
     *
     * @return 回退后的当前 {@link Room} 对象；若历史栈为空无法回退则返回 {@code null}.
     */
    public Room goBack() {
        if (roomHistory.isEmpty()) {
            return null;
        }
        this.currentRoom = roomHistory.pop();
        return this.currentRoom;
    }

    /**
     * 清空玩家的访问路径历史栈.
     */
    public void clearHistory() {
        roomHistory.clear();
    }

    /**
     * 获取当前访问路径历史栈中的记录条数.
     *
     * @return 可回退的历史步数.
     */
    public int getHistorySize() {
        return roomHistory.size();
    }

    /**
     * 获取玩家允许携带的最大负重上限.
     *
     * @return 最大负重整数值.
     */
    public int getMaxWeight() {
        return maxWeight;
    }

    /**
     * 提升玩家的最大负重能力（例如吃掉魔法饼干后触发）.
     *
     * @param delta 增加的负重上限值，必须大于 0.
     * @throws IllegalArgumentException 当 {@code delta} 不大于 0 时抛出.
     */
    public void increaseMaxWeight(int delta) {
        if (delta <= 0) {
            throw new IllegalArgumentException("Weight increase must be positive.");
        }
        this.maxWeight += delta;
    }

    /**
     * 计算玩家当前随身携带的所有物品的总重量.
     *
     * @return 背包中全部物品的重量之和.
     */
    public int getCurrentWeight() {
        int totalWeight = 0;
        for (Item item : carriedItems) {
            totalWeight += item.getWeight();
        }
        return totalWeight;
    }

    /**
     * 计算玩家当前剩余可用的负重空间.
     *
     * @return 剩余负重容量（{@code maxWeight - currentWeight}）.
     */
    public int getRemainingCapacity() {
        return maxWeight - getCurrentWeight();
    }

    /**
     * 判断玩家当前是否具备拾取并携带指定物品的能力.
     *
     * @param item 待检验的物品对象.
     * @return 当物品非空、允许被拾取且未超出最大负重上限时返回 {@code true}，否则返回 {@code false}.
     */
    public boolean canCarry(Item item) {
        return item != null
                && item.canBePickedUp()
                && getCurrentWeight() + item.getWeight() <= maxWeight;
    }

    /**
     * 尝试从当前房间拾取指定名称的物品放入玩家背包.
     *
     * <p>只有当物品存在于当前房间、允许被拾取且加入后总重量不超过 {@link #maxWeight} 时才执行转移。
     *
     * @param itemName 待拾取的物品名称（忽略大小写）.
     * @return 成功拾取的 {@link Item} 对象；若物品不存在、不可拾取或超重则返回 {@code null}.
     */
    public Item takeItem(String itemName) {
        Item item = currentRoom.getItem(itemName);
        if (!canCarry(item)) {
            return null;
        }
        currentRoom.removeItem(itemName);
        carriedItems.add(item);
        return item;
    }

    /**
     * 按名称在玩家随身物品中查找指定物品（不移除，忽略大小写）.
     *
     * @param itemName 待查找的物品名称.
     * @return 匹配的 {@link Item} 实例；若未携带则返回 {@code null}.
     */
    public Item getCarriedItem(String itemName) {
        if (itemName == null || itemName.isBlank()) {
            return null;
        }
        for (Item item : carriedItems) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 按名称从玩家背包中移除一件物品但不放回当前房间（用于消耗品如魔法饼干）.
     *
     * @param itemName 待消耗移除的物品名称（忽略大小写）.
     * @return 被移除的 {@link Item} 实例；若未携带则返回 {@code null}.
     */
    public Item removeCarriedItem(String itemName) {
        if (itemName == null || itemName.isBlank()) {
            return null;
        }
        Iterator<Item> iterator = carriedItems.iterator();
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
     * 从玩家背包中丢弃指定名称的物品并放置到当前所在房间中.
     *
     * @param itemName 待丢弃的物品名称（忽略大小写）.
     * @return 被丢弃的 {@link Item} 实例；若玩家未携带该物品则返回 {@code null}.
     */
    public Item dropItem(String itemName) {
        Item dropped = removeCarriedItem(itemName);
        if (dropped == null) {
            return null;
        }
        currentRoom.addItem(dropped);
        return dropped;
    }

    /**
     * 将玩家随身携带的全部物品一次性丢弃到当前所在房间中.
     *
     * @return 本次被丢弃的全部物品的不可变列表；若背包原本为空则返回空列表.
     */
    public List<Item> dropAllItems() {
        if (carriedItems.isEmpty()) {
            return Collections.emptyList();
        }
        List<Item> dropped = new ArrayList<>(carriedItems);
        for (Item item : dropped) {
            currentRoom.addItem(item);
        }
        carriedItems.clear();
        return Collections.unmodifiableList(dropped);
    }

    /**
     * 获取玩家当前随身携带全部物品的不可变列表视图.
     *
     * @return 不可变的随身物品列表.
     */
    public List<Item> getCarriedItems() {
        return Collections.unmodifiableList(carriedItems);
    }

    /**
     * 生成玩家随身携带物品及当前负重状态的格式化文本描述.
     *
     * @return 包含随身物品明细、当前总重量与负重上限的展示字符串.
     */
    public String getCarriedItemsDescription() {
        int currentWeight = getCurrentWeight();
        if (carriedItems.isEmpty()) {
            return "Carried items (total weight: 0/" + maxWeight + "): none";
        }
        StringBuilder builder = new StringBuilder("Carried items (total weight: ")
                .append(currentWeight)
                .append('/')
                .append(maxWeight)
                .append("):");
        for (Item item : carriedItems) {
            builder.append("\n  - ").append(item);
        }
        return builder.toString();
    }
}
