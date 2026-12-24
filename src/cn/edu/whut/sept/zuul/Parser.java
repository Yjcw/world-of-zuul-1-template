package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 游戏命令行解析器类.
 *
 * <p>该类负责从标准输入流读取玩家键入的一行文本，提取前两个空白分隔的词元，
 * 并借助 {@link CommandWords} 校验首词是否为有效命令，最终封装成 {@link Command} 对象返回。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Parser {
    /** 持有全部合法命令词的校验对象. */
    private CommandWords commands;
    /** 用于读取用户输入行的标准输入扫描器. */
    private Scanner reader;

    /**
     * 构造默认解析器，初始化合法命令词表并绑定标准输入流 {@code System.in}.
     */
    public Parser() {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 从输入流读取一行用户输入并将其解析为 {@link Command} 对象.
     *
     * <p>每次调用会先打印命令提示符 {@code "> "}，随后提取输入行的前两个单词；
     * 若首个单词在合法命令集合中，则生成有效命令对象，否则生成命令动词为 {@code null} 的未知命令对象。
     *
     * @return 封装解析结果的 {@link Command} 对象.
     */
    public Command getCommand() {
        String inputLine;
        String word1 = null;
        String word2 = null;

        // 打印输入提示符并读取一整行用户输入
        System.out.print("> ");
        inputLine = reader.nextLine();

        // 对输入行按空白符分词，仅提取前两个词元
        Scanner tokenizer = new Scanner(inputLine);
        if (tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if (tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        // 校验首词是否为已注册命令词，决定返回有效命令或未知命令
        if (commands.isCommand(word1)) {
            return new Command(word1, word2);
        } else {
            return new Command(null, word2);
        }
    }

    /**
     * 在标准输出打印当前游戏支持的所有合法命令词列表.
     */
    public void showCommands() {
        commands.showAll();
    }
}
