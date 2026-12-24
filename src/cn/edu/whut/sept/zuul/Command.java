package cn.edu.whut.sept.zuul;

/**
 * 封装玩家输入的一条游戏命令的数据类.
 *
 * <p>每条命令最多由两个单词组成：第一个单词表示命令动词（如 {@code "go"}、{@code "quit"}），
 * 第二个单词表示命令的可选参数（如方向 {@code "north"}）。若首词无法识别，则将其记录为 {@code null}。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Command {
    /** 已识别的命令动词；若命令非法则为 {@code null}. */
    private String commandWord;
    /** 命令附带的第二参数词；若未提供参数则为 {@code null}. */
    private String secondWord;

    /**
     * 创建一个命令对象.
     *
     * <p>调用方应确保传入的第一个参数为合法命令词，或在命令无法识别时传入 {@code null}。
     *
     * @param firstWord  命令的第一个单词（命令动词），未知命令时为 {@code null}.
     * @param secondWord 命令的第二个单词（命令参数），无参数时为 {@code null}.
     */
    public Command(String firstWord, String secondWord) {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取该命令的命令动词.
     *
     * @return 命令的第一个单词；如果该命令为未知命令则返回 {@code null}.
     */
    public String getCommandWord() {
        return commandWord;
    }

    /**
     * 获取该命令的第二参数词.
     *
     * @return 命令的第二个单词；如果未提供第二参数则返回 {@code null}.
     */
    public String getSecondWord() {
        return secondWord;
    }

    /**
     * 判断当前命令是否为系统无法识别的未知命令.
     *
     * @return 若命令动词为 {@code null} 则返回 {@code true}，否则返回 {@code false}.
     */
    public boolean isUnknown() {
        return (commandWord == null);
    }

    /**
     * 判断当前命令是否包含第二个单词参数.
     *
     * @return 若第二参数词不为 {@code null} 则返回 {@code true}，否则返回 {@code false}.
     */
    public boolean hasSecondWord() {
        return (secondWord != null);
    }
}
