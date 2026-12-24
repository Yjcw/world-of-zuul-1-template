package cn.edu.whut.sept.zuul;

/**
 * 该类是“World-of-Zuul”应用程序的主类.
 *
 * <p>《World of Zuul》是一款简单的文本冒险游戏，用户可以在由多个房间组成的迷宫中探险。
 * 如果想开始执行这个游戏，用户需要创建 {@code Game} 类的一个实例并调用 {@link #play()} 方法。
 *
 * <p>{@code Game} 类的实例将创建并初始化所有其他核心对象：它创建所有房间并将它们连接成迷宫；
 * 它创建解析器以接收用户输入，将用户输入转换成命令对象后开始运行游戏主循环。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game {
    /** 用于读取和解析玩家输入指令的命令行解析器. */
    private Parser parser;
    /** 玩家当前所处的房间对象. */
    private Room currentRoom;

    /**
     * 创建游戏实例并初始化内部房间地图与命令解析器.
     */
    public Game() {
        createRooms();
        parser = new Parser();
    }

    /**
     * 创建所有房间对象并连接各方向的出口，构建大学校园迷宫地图.
     */
    private void createRooms() {
        Room outside;
        Room theater;
        Room pub;
        Room lab;
        Room office;

        // 创建校园中的各个房间实例
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // 初始化各个房间的方向出口，建立双向通路
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        // 游戏初始位置设定在大学主入口外
        currentRoom = outside;
    }

    /**
     * 游戏主控循环，持续读取并执行玩家命令，直到用户输入退出命令后结束程序.
     */
    public void play() {
        printWelcome();

        // 进入主命令循环：反复解析并执行指令，直至返回退出信号
        boolean finished = false;
        while (!finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出游戏启动时的欢迎信息及初始房间描述.
     */
    private void printWelcome() {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行用户输入的游戏指令.
     *
     * <p>根据命令动词分派至相应的业务处理方法；若指令无法识别，则给出提示并继续游戏。
     *
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成.
     * @return 如果执行的是游戏结束指令则返回 {@code true}，否则返回 {@code false}.
     */
    private boolean processCommand(Command command) {
        boolean wantToQuit = false;

        // 若指令动词未知，直接提示用户并继续游戏循环
        if (command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        // 根据命令关键字分派到具体的指令处理逻辑
        String commandWord = command.getCommandWord();
        if (commandWord.equals("help")) {
            printHelp();
        } else if (commandWord.equals("go")) {
            goRoom(command);
        } else if (commandWord.equals("quit")) {
            wantToQuit = quit(command);
        }
        return wantToQuit;
    }

    /**
     * 执行 {@code help} 指令，在终端打印游戏背景提示与所有可用命令列表.
     */
    private void printHelp() {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 执行 {@code go} 指令，尝试向当前房间的指定方向出口移动.
     *
     * <p>如果该方向连接了另一个房间，则更新当前位置并输出新房间描述；
     * 若未指定方向或该方向不存在出口，则打印相应的错误提示信息。
     *
     * @param command 包含移动方向（第二参数）的命令对象.
     */
    private void goRoom(Command command) {
        if (!command.hasSecondWord()) {
            // 未提供方向参数时无法确定移动目标
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        // 查询当前房间对应方向的相邻房间
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        } else {
            currentRoom = nextRoom;
            System.out.println(currentRoom.getLongDescription());
        }
    }

    /**
     * 执行 {@code quit} 指令以结束游戏.
     *
     * <p>如果用户在 {@code quit} 后附加了多余参数，则视为无效退出请求并提示确认。
     *
     * @param command 玩家输入的退出命令对象.
     * @return 如果确认需要退出游戏则返回 {@code true}，否则返回 {@code false}.
     */
    private boolean quit(Command command) {
        if (command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        } else {
            return true;
        }
    }
}
