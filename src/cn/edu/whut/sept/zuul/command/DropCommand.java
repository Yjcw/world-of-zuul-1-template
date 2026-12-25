package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Item;
import cn.edu.whut.sept.zuul.Player;

import java.util.List;

/**
 * {@code drop} 丢弃物品命令处理器.
 *
 * <p>支持 {@code drop <item>} 丢弃单件随身物品至当前房间，以及 {@code drop all}
 * 一次性丢弃背包中的所有随身物品至当前房间。
 *
 * @author World-of-Zuul Contributors
 * @version 1.0
 */
public class DropCommand implements CommandHandler {

    /** 表示丢弃全部随身物品的特殊参数关键字. */
    public static final String DROP_ALL_KEYWORD = "all";

    /**
     * 构造 {@code drop} 命令处理器实例.
     */
    public DropCommand() {
    }

    /**
     * 执行 {@code drop <item>} 或 {@code drop all} 指令.
     *
     * @param game    当前游戏上下文对象.
     * @param command 包含目标物品名或 {@code all} 关键字的命令对象.
     * @return 始终返回 {@code false}，表示继续游戏循环.
     */
    @Override
    public boolean execute(Game game, Command command) {
        if (!command.hasSecondWord()) {
            game.getOutput().println("Drop what? Usage: drop <item-name> or drop all");
            return false;
        }

        String target = command.getSecondWord();
        Player player = game.getPlayer();

        if (DROP_ALL_KEYWORD.equalsIgnoreCase(target)) {
            List<Item> droppedItems = player.dropAllItems();
            if (droppedItems.isEmpty()) {
                game.getOutput().println("You are not carrying any items to drop.");
            } else {
                game.getOutput().println(
                        "You dropped all " + droppedItems.size()
                                + " item(s) into the room. Current load: "
                                + player.getCurrentWeight() + "/" + player.getMaxWeight() + ".");
            }
            return false;
        }

        Item dropped = player.dropItem(target);
        if (dropped == null) {
            game.getOutput().println("You are not carrying '" + target + "'.");
        } else {
            game.getOutput().println(
                    "You dropped: " + dropped
                            + ". Current load: " + player.getCurrentWeight()
                            + "/" + player.getMaxWeight() + ".");
        }
        return false;
    }
}
