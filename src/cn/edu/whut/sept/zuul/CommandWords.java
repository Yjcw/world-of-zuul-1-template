package cn.edu.whut.sept.zuul;

import cn.edu.whut.sept.zuul.command.BackCommand;
import cn.edu.whut.sept.zuul.command.CommandHandler;
import cn.edu.whut.sept.zuul.command.DropCommand;
import cn.edu.whut.sept.zuul.command.EatCommand;
import cn.edu.whut.sept.zuul.command.GoCommand;
import cn.edu.whut.sept.zuul.command.HelpCommand;
import cn.edu.whut.sept.zuul.command.ItemsCommand;
import cn.edu.whut.sept.zuul.command.LookCommand;
import cn.edu.whut.sept.zuul.command.QuitCommand;
import cn.edu.whut.sept.zuul.command.TakeCommand;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 基于注册表模式维护游戏所有合法命令词及其对应处理器的类.
 *
 * <p>内部使用 {@link LinkedHashMap} 按注册顺序保存“命令动词 -&gt; {@link CommandHandler}”映射，
 * 支持动态注册新命令而不修改既有调度逻辑，彻底替代硬编码的字符串数组与分支判断。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 2.0
 */
public class CommandWords {
    /** 有序映射表，存储已注册命令词及其对应的命令处理器实例. */
    private final Map<String, CommandHandler> commands;

    /**
     * 构造命令注册表并自动注册全部内置游戏命令.
     */
    public CommandWords() {
        this(true);
    }

    /**
     * 构造命令注册表，可选择是否预加载默认内置命令.
     *
     * @param registerDefaults 为 {@code true} 时注册核心内置命令，为 {@code false} 时创建空注册表.
     */
    public CommandWords(boolean registerDefaults) {
        this.commands = new LinkedHashMap<>();
        if (registerDefaults) {
            registerDefaultCommands();
        }
    }

    /**
     * 注册系统默认提供的核心游戏命令.
     */
    private void registerDefaultCommands() {
        registerCommand("go", new GoCommand());
        registerCommand("quit", new QuitCommand());
        registerCommand("help", new HelpCommand());
        registerCommand("look", new LookCommand());
        registerCommand("back", new BackCommand());
        registerCommand("take", new TakeCommand());
        registerCommand("drop", new DropCommand());
        registerCommand("items", new ItemsCommand());
        registerCommand("eat", new EatCommand());
    }

    /**
     * 向命令注册表注册或替换一条命令及其对应的处理器.
     *
     * @param commandWord 命令动词字符串，不可为 {@code null} 或空白.
     * @param handler     对应的 {@link CommandHandler} 实现对象，不可为 {@code null}.
     * @throws IllegalArgumentException 当命令词为空白或处理器为 {@code null} 时抛出.
     */
    public void registerCommand(String commandWord, CommandHandler handler) {
        if (commandWord == null || commandWord.isBlank()) {
            throw new IllegalArgumentException("Command word must not be null or blank.");
        }
        if (handler == null) {
            throw new IllegalArgumentException("Command handler must not be null.");
        }
        commands.put(commandWord, handler);
    }

    /**
     * 根据命令动词查询对应的命令处理器.
     *
     * @param commandWord 待查询的命令动词.
     * @return 已注册的 {@link CommandHandler}；若未注册则返回 {@code null}.
     */
    public CommandHandler getHandler(String commandWord) {
        if (commandWord == null) {
            return null;
        }
        return commands.get(commandWord);
    }

    /**
     * 检查给定字符串是否为已注册的合法游戏命令词.
     *
     * @param aString 待校验的命令词字符串.
     * @return 若该命令词存在于注册表中则返回 {@code true}，否则返回 {@code false}.
     */
    public boolean isCommand(String aString) {
        return aString != null && commands.containsKey(aString);
    }

    /**
     * 按注册顺序返回全部合法命令词组成的空格分隔字符串.
     *
     * <p>本方法仅返回格式化后的文本而不直接操作标准输出，便于解耦展示层与自动化测试。
     *
     * @return 以单个空格分隔的全部已注册命令词列表字符串.
     */
    public String getCommandList() {
        return String.join(" ", commands.keySet());
    }

    /**
     * 返回所有已注册命令词的不可变视图集合.
     *
     * @return 按注册顺序排列的不可变命令词集合.
     */
    public Set<String> getCommandNames() {
        return Collections.unmodifiableSet(commands.keySet());
    }
}
