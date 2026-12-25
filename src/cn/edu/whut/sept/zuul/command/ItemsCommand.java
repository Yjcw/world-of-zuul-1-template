package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;

/**
 * {@code items} 物品清点命令处理器.
 *
 * <p>同时输出当前房间内所有物品及其总重量，以及玩家随身携带的全部物品、当前总重量与负重上限。
 *
 * @author World-of-Zuul Contributors
 * @version 1.0
 */
public class ItemsCommand implements CommandHandler {

    /**
     * 构造 {@code items} 命令处理器实例.
     */
    public ItemsCommand() {
    }

    /**
     * 执行 {@code items} 指令，展示房间与玩家背包中的全部物品及总重信息.
     *
     * @param game    当前游戏上下文对象.
     * @param command 玩家输入的物品查看命令对象.
     * @return 始终返回 {@code false}，表示继续游戏循环.
     */
    @Override
    public boolean execute(Game game, Command command) {
        if (command.hasSecondWord()) {
            game.getOutput().println("The 'items' command does not take arguments. Just type 'items'.");
            return false;
        }

        Player player = game.getPlayer();
        Room currentRoom = player.getCurrentRoom();

        game.getOutput().println("Room: " + currentRoom.getShortDescription());
        game.getOutput().println(currentRoom.getItemsDescription());
        game.getOutput().println(player.getCarriedItemsDescription());
        return false;
    }
}
