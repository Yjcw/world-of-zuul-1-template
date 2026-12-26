package cn.edu.whut.sept.zuul;

import cn.edu.whut.sept.zuul.command.CommandHandler;
import cn.edu.whut.sept.zuul.command.EatCommand;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * “World-of-Zuul”文本冒险游戏的主控类.
 *
 * <p>负责初始化房间迷宫、玩家对象、命令注册表与解析器，并驱动交互式主命令循环。
 * 命令分派基于命令模式与 {@link CommandWords} 注册表实现，无需在 {@link #processCommand(Command)}
 * 中维护任何 {@code if-else} 分支，新命令可通过 {@link #registerCommand(String, CommandHandler)}
 * 无侵入式接入。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 2.0
 */
public class Game {
    /** 持有全部合法命令及其处理器的命令注册表. */
    private final CommandWords commandWords;
    /** 用于读取和解析玩家输入指令的命令行解析器. */
    private final Parser parser;
    /** 游戏文本输出流，支持在测试中注入自定义流以捕获输出. */
    private final PrintStream output;
    /** 随机数生成器，支持在测试中注入固定种子实现确定性行为. */
    private final Random random;
    /** 迷宫中所有已创建普通房间的列表，便于遍历查询与随机事件分配. */
    private final List<Room> rooms;
    /** 随机放置魔法饼干的目标房间引用，便于查询与自动化测试验证. */
    private Room cookieRoom;
    /** 大学迷宫中接入的随机传送室引用，便于查询与自动化测试验证. */
    private TransporterRoom transporterRoom;
    /** 当前参与游戏的玩家实体对象. */
    private Player player;

    /**
     * 使用默认标准输入流、标准输出流与默认随机数生成器构造游戏实例.
     */
    public Game() {
        this(System.in, System.out, new Random());
    }

    /**
     * 构造支持依赖注入的游戏实例，便于自动化单元测试与集成测试.
     *
     * @param input  命令输入流，不可为 {@code null}.
     * @param output 游戏输出流，不可为 {@code null}.
     * @param random 随机数生成器，不可为 {@code null}.
     * @throws IllegalArgumentException 当任一注入参数为 {@code null} 时抛出.
     */
    public Game(InputStream input, PrintStream output, Random random) {
        if (input == null) {
            throw new IllegalArgumentException("InputStream must not be null.");
        }
        if (output == null) {
            throw new IllegalArgumentException("PrintStream must not be null.");
        }
        if (random == null) {
            throw new IllegalArgumentException("Random must not be null.");
        }
        this.output = output;
        this.random = random;
        this.rooms = new ArrayList<>();
        this.commandWords = new CommandWords();
        this.parser = new Parser(commandWords, input, output);
        createRooms();
    }

    /**
     * 创建所有房间对象、连接各方向出口、放置主题物品并初始化玩家起始位置.
     */
    private void createRooms() {
        Room outside = new Room("outside the main entrance of the university");
        Room theater = new Room("in a lecture theater");
        Room pub = new Room("in the campus pub");
        Room lab = new Room("in a computing lab");
        Room office = new Room("in the computing admin office");

        // 建立校园各房间之间的双向通道
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        // 在各房间放置具有校园主题感的初始物品（含可拾取物品与不可移动重物）
        outside.addItem(new Item("map", "a folded campus map", 1, true));
        outside.addItem(new Item("statue", "a heavy bronze university founder statue", 50, false));

        theater.addItem(new Item("script", "a vintage drama script", 2, true));
        theater.addItem(new Item("projector", "a bolted-down ceiling projector", 30, false));

        pub.addItem(new Item("mug", "a ceramic campus pub mug", 2, true));
        pub.addItem(new Item("snack", "a bag of salted pretzels", 1, true));

        lab.addItem(new Item("laptop", "a heavy workstation laptop", 6, true));
        lab.addItem(new Item("server", "a bolted-down rack server cabinet", 100, false));

        office.addItem(new Item("key", "a silver master office key", 1, true));
        office.addItem(new Item("textbook", "a thick software engineering textbook", 5, true));

        // 记录所有普通房间，方便随机放置魔法饼干、配置传送室及测试查询
        rooms.add(outside);
        rooms.add(theater);
        rooms.add(pub);
        rooms.add(lab);
        rooms.add(office);

        // 创建随机传送室并挂载到计算实验室南侧出口，传送目标覆盖全部普通房间
        this.transporterRoom = new TransporterRoom(
                "in a mysterious teleportation chamber", rooms, random);
        lab.setExit("south", this.transporterRoom);

        // 借助可注入的 Random 在普通房间中随机放置一块魔法饼干
        placeMagicCookie();

        // 初始化玩家对象并将其置于大学正门外起点
        this.player = new Player(outside);
    }

    /**
     * 使用游戏随机数生成器在迷宫的某个普通房间中随机放置一块魔法饼干.
     */
    private void placeMagicCookie() {
        if (rooms.isEmpty()) {
            return;
        }
        int targetIndex = random.nextInt(rooms.size());
        this.cookieRoom = rooms.get(targetIndex);
        this.cookieRoom.addItem(new Item(
                EatCommand.MAGIC_COOKIE_NAME,
                "a glowing magic cookie that boosts carrying capacity",
                1,
                true));
    }

    /**
     * 游戏主控循环，持续读取并执行玩家命令，直至退出或输入流结束.
     */
    public void play() {
        printWelcome();

        boolean finished = false;
        while (!finished) {
            Command command = parser.getCommand();
            if (command == null) {
                // 输入流到达末尾（EOF）时安全结束游戏循环
                break;
            }
            finished = processCommand(command);
        }
        output.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向游戏输出流打印欢迎语以及玩家当前所处房间的完整描述.
     */
    private void printWelcome() {
        output.println();
        output.println("Welcome to the World of Zuul!");
        output.println("World of Zuul is a new, incredibly boring adventure game.");
        output.println("Type 'help' if you need help.");
        output.println();
        output.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 基于命令注册表分派并执行一条已解析的游戏命令.
     *
     * <p>本方法通过 {@link CommandWords#getHandler(String)} 直接查表调用对应的 {@link CommandHandler}，
     * 不包含任何命令分支判断，完全符合开闭原则（OCP）。
     *
     * @param command 待处理的游戏指令对象.
     * @return 如果执行的是退出指令则返回 {@code true}，否则返回 {@code false}.
     */
    public boolean processCommand(Command command) {
        if (command == null || command.isUnknown()) {
            output.println("I don't know what you mean...");
            return false;
        }

        CommandHandler handler = commandWords.getHandler(command.getCommandWord());
        if (handler == null) {
            output.println("I don't know what you mean...");
            return false;
        }
        return handler.execute(this, command);
    }

    /**
     * 向当前游戏实例动态注册新的命令处理器.
     *
     * @param commandWord 命令动词字符串.
     * @param handler     对应的命令处理器实现.
     */
    public void registerCommand(String commandWord, CommandHandler handler) {
        commandWords.registerCommand(commandWord, handler);
    }

    /**
     * 通过房间多态钩子 {@link Room#onEnter(Game)} 引导玩家进入指定房间，并输出最终落点描述.
     *
     * <p>普通房间会记录路径历史并停留在目标房间；{@link TransporterRoom} 则会自动触发随机传送
     * 并清空路径历史栈。
     *
     * @param nextRoom 玩家即将进入的目标房间，不可为 {@code null}.
     * @throws IllegalArgumentException 当 {@code nextRoom} 为 {@code null} 时抛出.
     */
    public void enterRoom(Room nextRoom) {
        if (nextRoom == null) {
            throw new IllegalArgumentException("Next room must not be null.");
        }
        Room finalRoom = nextRoom.onEnter(this);
        output.println(finalRoom.getLongDescription());
    }

    /**
     * 获取迷宫中所有普通房间的不可变列表视图.
     *
     * @return 不可变的普通房间列表.
     */
    public List<Room> getRooms() {
        return Collections.unmodifiableList(rooms);
    }

    /**
     * 获取初始放置魔法饼干的房间对象.
     *
     * @return 初始放置了 {@code cookie} 的 {@link Room} 实例.
     */
    public Room getCookieRoom() {
        return cookieRoom;
    }

    /**
     * 获取地图中接入的传送室对象.
     *
     * @return 迷宫中的 {@link TransporterRoom} 实例.
     */
    public TransporterRoom getTransporterRoom() {
        return transporterRoom;
    }

    /**
     * 获取当前游戏中的玩家对象.
     *
     * @return 玩家 {@link Player} 实例.
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * 获取当前游戏使用的命令行解析器.
     *
     * @return 解析器 {@link Parser} 实例.
     */
    public Parser getParser() {
        return parser;
    }

    /**
     * 获取当前游戏关联的命令注册表.
     *
     * @return 命令注册表 {@link CommandWords} 实例.
     */
    public CommandWords getCommandWords() {
        return commandWords;
    }

    /**
     * 获取游戏输出流.
     *
     * @return 当前游戏使用的 {@link PrintStream} 输出流.
     */
    public PrintStream getOutput() {
        return output;
    }

    /**
     * 获取游戏随机数生成器.
     *
     * @return 当前游戏使用的 {@link Random} 实例.
     */
    public Random getRandom() {
        return random;
    }
}
