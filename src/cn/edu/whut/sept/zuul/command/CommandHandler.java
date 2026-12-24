package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Game;

/**
 * 游戏命令处理器函数式接口.
 *
 * <p>基于命令模式将每条具体游戏指令的执行逻辑封装为独立处理器对象，
 * 由 {@link cn.edu.whut.sept.zuul.CommandWords} 注册表按命令词索引并动态分派，
 * 从而在新增命令时无需修改 {@link Game} 的核心调度逻辑。
 *
 * @author World-of-Zuul Contributors
 * @version 1.0
 */
@FunctionalInterface
public interface CommandHandler {

    /**
     * 在给定的游戏上下文中执行对应的玩家指令.
     *
     * @param game    当前运行的游戏实例，用于访问玩家状态、房间地图及输出流.
     * @param command 玩家输入的已解析命令对象.
     * @return 如果执行该命令后应结束游戏主循环则返回 {@code true}，否则返回 {@code false}.
     */
    boolean execute(Game game, Command command);
}
