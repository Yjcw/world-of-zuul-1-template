package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Item;
import cn.edu.whut.sept.zuul.Player;
import cn.edu.whut.sept.zuul.Room;

/**
 * {@code eat} 食用命令处理器（支持食用魔法饼干 {@code cookie}）.
 *
 * <p>当玩家输入 {@code eat cookie} 时，优先从玩家背包中查找并消耗魔法饼干；
 * 若背包中没有，则进一步检查当前房间地面是否存在魔法饼干。消耗成功后提升玩家最大负重上限。
 *
 * @author World-of-Zuul Contributors
 * @version 1.0
 */
public class EatCommand implements CommandHandler {
    /** 魔法饼干的标准物品名称常量. */
    public static final String MAGIC_COOKIE_NAME = "cookie";
    /** 吃掉一块魔法饼干后增加的最大负重上限值. */
    public static final int COOKIE_CAPACITY_BONUS = 10;

    /**
     * 构造 {@code eat} 命令处理器实例.
     */
    public EatCommand() {
    }

    /**
     * 执行 {@code eat cookie} 指令.
     *
     * @param game    当前游戏上下文对象.
     * @param command 包含待食用物品名称（第二参数）的命令对象.
     * @return 始终返回 {@code false}，表示继续游戏循环.
     */
    @Override
    public boolean execute(Game game, Command command) {
        if (!command.hasSecondWord()) {
            game.getOutput().println("Eat what? Usage: eat cookie");
            return false;
        }

        String target = command.getSecondWord();
        if (!MAGIC_COOKIE_NAME.equalsIgnoreCase(target)) {
            game.getOutput().println("You cannot eat '" + target + "'. Only a magic 'cookie' can be eaten.");
            return false;
        }

        Player player = game.getPlayer();
        Room currentRoom = player.getCurrentRoom();

        // 优先消耗随身携带的魔法饼干，其次尝试直接食用当前房间内的魔法饼干
        Item cookie = player.removeCarriedItem(MAGIC_COOKIE_NAME);
        if (cookie == null) {
            cookie = currentRoom.removeItem(MAGIC_COOKIE_NAME);
        }

        if (cookie == null) {
            game.getOutput().println("There is no magic cookie here or in your inventory.");
            return false;
        }

        player.increaseMaxWeight(COOKIE_CAPACITY_BONUS);
        game.getOutput().println(
                "You ate the magic cookie! Your carrying capacity increased by "
                        + COOKIE_CAPACITY_BONUS + " to " + player.getMaxWeight() + ".");
        return false;
    }
}
