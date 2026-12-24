package cn.edu.whut.sept.zuul;

/**
 * 游戏玩家实体类.
 *
 * <p>封装玩家的基本身份信息（如姓名）以及在迷宫中所处的当前房间，
 * 将玩家状态从 {@link Game} 主控类中解耦，为后续扩展历史路径与背包负重能力奠定基础。
 *
 * @author World-of-Zuul Contributors
 * @version 1.0
 */
public class Player {
    /** 玩家默认名称常量. */
    public static final String DEFAULT_NAME = "Adventurer";

    /** 玩家姓名. */
    private final String name;
    /** 玩家当前所在的房间对象. */
    private Room currentRoom;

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
     * 将玩家移动到指定的目标房间.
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
}
