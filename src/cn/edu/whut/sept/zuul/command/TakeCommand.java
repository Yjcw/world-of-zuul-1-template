package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Item;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;

/**
 * {@code take} 拾取物品命令处理器.
 *
 * <p>支持玩家拾取当前房间内指定名称的物件并收入背包；
 * 针对缺少物品名参数、房间中无此物品、物品不可拾取以及拾取后超重四种异常情况均输出清晰反馈。
 *
 * @author World-of-Zuul Contributors
 * @version 1.0
 */
public class TakeCommand implements CommandHandler {

    /**
     * 构造 {@code take} 命令处理器实例.
     */
    public TakeCommand() {
    }

    /**
     * 执行 {@code take <item>} 拾取指令.
     *
     * @param game    当前游戏上下文对象.
     * @param command 包含目标物品名称（第二参数）的命令对象.
     * @return 始终返回 {@code false}，表示继续游戏循环.
     */
    @Override
    public boolean execute(Game game, Command command) {
        if (!command.hasSecondWord()) {
            game.getOutput().println("Take what? Usage: take <item-name>");
            return false;
        }

        String itemName = command.getSecondWord();
        Player player = game.getPlayer();
        Room currentRoom = player.getCurrentRoom();
        Item item = currentRoom.getItem(itemName);

        if (item == null) {
            game.getOutput().println("There is no '" + itemName + "' in this room.");
            return false;
        }

        if (!item.canBePickedUp()) {
            game.getOutput().println("You cannot pick up '" + item.getName() + "'; it is immovable.");
            return false;
        }

        if (player.getCurrentWeight() + item.getWeight() > player.getMaxWeight()) {
            game.getOutput().println(
                    "Too heavy! Cannot pick up '" + item.getName()
                            + "' (weight: " + item.getWeight()
                            + "). Current load: " + player.getCurrentWeight()
                            + "/" + player.getMaxWeight() + ".");
            return false;
        }

        Item taken = player.takeItem(itemName);
        if (taken != null) {
            game.getOutput().println(
                    "You picked up: " + taken
                            + ". Current load: " + player.getCurrentWeight()
                            + "/" + player.getMaxWeight() + ".");
        }
        return false;
    }
}
