package cn.edu.whut.sept.zuul;

/**
 * 维护游戏所有合法命令词的词表类.
 *
 * <p>该类保存系统可识别的全部命令动词集合，供 {@link Parser} 在解析用户输入时进行合法性校验，
 * 并支持在帮助信息中展示所有可用命令。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class CommandWords {
    /** 常量数组，存储当前版本游戏支持的全部合法命令词. */
    private static final String[] validCommands = {
        "go", "quit", "help"
    };

    /**
     * 构造默认命令词表对象.
     */
    public CommandWords() {
        // 当前版本命令集合为静态常量数组，无需额外初始化操作
    }

    /**
     * 检查给定字符串是否为合法的游戏命令词.
     *
     * @param aString 待校验的命令词字符串.
     * @return 若该字符串存在于合法命令词数组中则返回 {@code true}，否则返回 {@code false}.
     */
    public boolean isCommand(String aString) {
        // 顺序比对输入词与内置合法命令列表
        for (int i = 0; i < validCommands.length; i++) {
            if (validCommands[i].equals(aString)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 将全部合法命令词输出到标准输出控制台.
     */
    public void showAll() {
        for (String command : validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
