package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.Room;

/**
 * {@code go} 移动命令处理器.
 *
 * <p>负责根据命令中的方向参数查找当前房间的对应出口，并将玩家移动至相邻房间；
 * 若缺少方向参数或目标方向无出口，则输出友好提示。
 *
 * @author World-of-Zuul Contributors
 * @version 1.0
 */
public class GoCommand implements CommandHandler {

    /**
     * 构造 {@code go} 命令处理器实例.
     */
    public GoCommand() {
    }

    /**
     * 执行 {@code go} 移动指令.
     *
     * @param game    当前游戏上下文对象.
     * @param command 包含目标方向（第二参数）的命令对象.
     * @return 始终返回 {@code false}，表示继续游戏循环.
     */
    @Override
    public boolean execute(Game game, Command command) {
        if (!command.hasSecondWord()) {
            // 未指明方向参数时提示玩家补充方向
            game.getOutput().println("Go where?");
            return false;
        }

        String direction = command.getSecondWord();
        Room currentRoom = game.getPlayer().getCurrentRoom();
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            game.getOutput().println("There is no door!");
        } else {
            game.enterRoom(nextRoom);
        }
        return false;
    }
}
