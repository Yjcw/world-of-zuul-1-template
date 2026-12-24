package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 游戏玩家实体类.
 *
 * <p>封装玩家的基本身份信息、当前所在房间以及基于栈结构（{@link Deque}）的房间访问历史，
 * 支持向新房间移动并逐层回退至起点。
 *
 * @author World-of-Zuul Contributors
 * @version 1.1
 */
public class Player {
    /** 玩家默认名称常量. */
    public static final String DEFAULT_NAME = "Adventurer";

    /** 玩家姓名. */
    private final String name;
    /** 玩家当前所在的房间对象. */
    private Room currentRoom;
    /** 记录玩家移动轨迹的历史房间栈（栈顶为最近离开的上一个房间）. */
    private final Deque<Room> roomHistory;

    /**
     * 使用默认名称和初始房间构造玩家对象.
     *
     * @param startingRoom 玩家进入游戏时所处的起始房间.
     * @throws IllegalArgumentException 当 {@code startingRoom} 为 {@code null} 时抛出.
     */
    public Player(Room startingRoom) {
        this(DEFAULT_NAME, startingRoom);
    }

    /**
     * 使用指定姓名和初始房间构造玩家对象.
     *
     * @param name         玩家姓名，不可为 {@code null} 或空白字符串.
     * @param startingRoom 玩家进入游戏时所处的起始房间，不可为 {@code null}.
     * @throws IllegalArgumentException 当 {@code name} 为空或 {@code startingRoom} 为 {@code null} 时抛出.
     */
    public Player(String name, Room startingRoom) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name must not be null or blank.");
        }
        if (startingRoom == null) {
            throw new IllegalArgumentException("Starting room must not be null.");
        }
        this.name = name;
        this.currentRoom = startingRoom;
        this.roomHistory = new ArrayDeque<>();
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
}
