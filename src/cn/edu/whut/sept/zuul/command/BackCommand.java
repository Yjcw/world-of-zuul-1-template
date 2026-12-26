package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;

/**
 * {@code back} 回退命令处理器.
 *
 * <p>基于 {@link Player} 内部维护的访问路径栈实现多级逐层回退，支持玩家连续回退直至游戏起点。
 * 若输入了多余参数或已处于起点无法继续回退，则输出明确的错误提示信息。
 *
 * @author World-of-Zuul Contributors
 * @version 1.0
 */
public class BackCommand implements CommandHandler {

    /**
     * 构造 {@code back} 命令处理器实例.
     */
    public BackCommand() {
    }

    /**
     * 执行 {@code back} 回退指令.
     *
     * @param game    当前游戏上下文对象.
     * @param command 玩家输入的回退命令对象.
     * @return 始终返回 {@code false}，表示继续游戏循环.
     */
    @Override
    public boolean execute(Game game, Command command) {
        if (command.hasSecondWord()) {
            game.getOutput().println("Back where? Just type 'back' without extra arguments.");
            return false;
        }

        Player player = game.getPlayer();
        if (!player.canGoBack()) {
            game.getOutput().println("You cannot go back any further; there is no previous room in history.");
            return false;
        }

        Room previousRoom = player.goBack();
        game.getOutput().println("You return to the previous room.");
        game.getOutput().println(previousRoom.getLongDescription());
        return false;
    }
}
