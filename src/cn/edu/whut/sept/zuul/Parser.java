package cn.edu.whut.sept.zuul;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * 游戏命令行解析器类.
 *
 * <p>负责从指定输入流读取玩家键入的一行文本，使用 {@code try-with-resources} 安全分词并提取前两个词元，
 * 借助 {@link CommandWords} 校验首词是否为有效命令，最终封装成 {@link Command} 对象返回。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 2.0
 */
public class Parser {
    /** 持有全部合法命令词与处理器的命令注册表. */
    private final CommandWords commands;
    /** 用于逐行读取用户输入的扫描器. */
    private final Scanner reader;
    /** 用于打印输入提示符的输出流. */
    private final PrintStream output;

    /**
     * 构造默认解析器，绑定内置命令注册表、标准输入流 {@code System.in} 与标准输出流 {@code System.out}.
     */
    public Parser() {
        this(new CommandWords(), System.in, System.out);
    }

    /**
     * 构造使用自定义输入流的解析器，便于自动化测试与脚本化输入.
     *
     * @param input 玩家命令输入流，不可为 {@code null}.
     * @throws IllegalArgumentException 当 {@code input} 为 {@code null} 时抛出.
     */
    public Parser(InputStream input) {
        this(new CommandWords(), input, System.out);
    }

    /**
     * 构造可完全注入依赖的命令行解析器.
     *
     * @param commands 命令注册表对象，不可为 {@code null}.
     * @param input    命令输入流，不可为 {@code null}.
     * @param output   提示符输出流，不可为 {@code null}.
     * @throws IllegalArgumentException 当任一参数为 {@code null} 时抛出.
     */
    public Parser(CommandWords commands, InputStream input, PrintStream output) {
        if (commands == null) {
            throw new IllegalArgumentException("CommandWords must not be null.");
        }
        if (input == null) {
            throw new IllegalArgumentException("InputStream must not be null.");
        }
        if (output == null) {
            throw new IllegalArgumentException("PrintStream must not be null.");
        }
        this.commands = commands;
        this.reader = new Scanner(input, StandardCharsets.UTF_8);
        this.output = output;
    }

    /**
     * 从输入流读取一行用户输入并将其解析为 {@link Command} 对象.
     *
     * <p>若输入流已到达末尾（EOF），则返回 {@code null} 以便主循环安全终止；
     * 否则读取整行并使用 {@code try-with-resources} 关闭临时分词器以防资源泄漏。
     *
     * @return 解析得到的 {@link Command} 对象；当输入流结束无更多行时返回 {@code null}.
     */
    public Command getCommand() {
        output.print("> ");

        if (!reader.hasNextLine()) {
            return null;
        }

        String inputLine = reader.nextLine();
        String word1 = null;
        String word2 = null;

        // 使用 try-with-resources 确保临时 Scanner 及时关闭，消除资源泄漏隐患
        try (Scanner tokenizer = new Scanner(inputLine)) {
            if (tokenizer.hasNext()) {
                word1 = tokenizer.next();
                if (tokenizer.hasNext()) {
                    word2 = tokenizer.next();
                }
            }
        }

        if (commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        return new Command(null, word2);
    }

    /**
     * 获取当前注册的所有合法命令词列表字符串.
     *
     * @return 空格分隔的可用命令词列表.
     */
    public String getCommandList() {
        return commands.getCommandList();
    }

    /**
     * 获取当前解析器关联的命令注册表对象.
     *
     * @return 关联的 {@link CommandWords} 实例.
     */
    public CommandWords getCommandWords() {
        return commands;
    }
}
