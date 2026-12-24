package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;

/**
 * {@code help} 帮助命令处理器.
 *
 * <p>负责向玩家输出游戏背景提示以及当前已注册的全部可用命令列表。
 *
 * @author World-of-Zuul Contributors
 * @version 1.0
 */
public class HelpCommand implements CommandHandler {

    /**
     * 构造 {@code help} 命令处理器实例.
     */
    public HelpCommand() {
    }

    /**
     * 执行 {@code help} 指令，向游戏输出流打印帮助信息及可用命令词.
     *
     * @param game    当前游戏上下文对象.
     * @param command 玩家输入的帮助命令对象.
     * @return 始终返回 {@code false}，表示继续游戏循环.
     */
    @Override
    public boolean execute(Game game, Command command) {
        game.getOutput().println("You are lost. You are alone. You wander");
        game.getOutput().println("around at the university.");
        game.getOutput().println();
        game.getOutput().println("Your command words are:");
        game.getOutput().println(game.getParser().getCommandList());
        return false;
    }
}
