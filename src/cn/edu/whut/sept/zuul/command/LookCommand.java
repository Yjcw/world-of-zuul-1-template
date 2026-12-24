package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Item;
import cn.edu.whut.sept.zuul.Room;

/**
 * {@code look} 观察命令处理器.
 *
 * <p>当不带参数调用时，输出玩家当前所在房间的完整描述（位置说明、可用出口与室内全部物品）；
 * 当附带物品名称参数时，尝试展示当前房间内对应物品的详细信息。
 *
 * @author World-of-Zuul Contributors
 * @version 1.0
 */
public class LookCommand implements CommandHandler {

    /**
     * 构造 {@code look} 命令处理器实例.
     */
    public LookCommand() {
    }

    /**
     * 执行 {@code look} 指令以查看当前房间或房间内指定物品的信息.
     *
     * @param game    当前游戏上下文对象.
     * @param command 玩家输入的观察命令对象.
     * @return 始终返回 {@code false}，表示继续游戏循环.
     */
    @Override
    public boolean execute(Game game, Command command) {
        Room currentRoom = game.getPlayer().getCurrentRoom();
        if (command.hasSecondWord()) {
            String target = command.getSecondWord();
            Item item = currentRoom.getItem(target);
            if (item != null) {
                game.getOutput().println("You inspect: " + item);
            } else {
                game.getOutput().println("There is no '" + target + "' here to look at.");
            }
            return false;
        }
        game.getOutput().println(currentRoom.getLongDescription());
        return false;
    }
}
