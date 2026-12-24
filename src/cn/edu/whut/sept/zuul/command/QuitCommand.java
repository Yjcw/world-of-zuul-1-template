package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;

/**
 * {@code quit} 退出命令处理器.
 *
 * <p>当玩家不带附加参数输入 {@code quit} 时发出退出游戏信号；
 * 若带有额外参数则提示确认，防止误操作退出。
 *
 * @author World-of-Zuul Contributors
 * @version 1.0
 */
public class QuitCommand implements CommandHandler {

    /**
     * 构造 {@code quit} 命令处理器实例.
     */
    public QuitCommand() {
    }

    /**
     * 执行 {@code quit} 指令.
     *
     * @param game    当前游戏上下文对象.
     * @param command 玩家输入的退出命令对象.
     * @return 若未附带多余参数则返回 {@code true} 结束游戏，否则返回 {@code false}.
     */
    @Override
    public boolean execute(Game game, Command command) {
        if (command.hasSecondWord()) {
            game.getOutput().println("Quit what?");
            return false;
        }
        return true;
    }
}
