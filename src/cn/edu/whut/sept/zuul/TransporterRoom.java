package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * 具有随机传送功能的特殊房间类，继承自 {@link Room}.
 *
 * <p>通过重写 {@link #onEnter(Game)} 生命周期钩子体现面向对象继承与多态特性：
 * 每当玩家进入传送室时，房间自动借助可注入的 {@link Random} 从候选目标普通房间中随机挑选一间，
 * 将玩家瞬间传送过去并清空玩家此前的路径历史栈，从而彻底避免执行 {@code back} 命令时再次掉入传送循环。
 *
 * @author World-of-Zuul Contributors
 * @version 1.0
 */
public class TransporterRoom extends Room {
    /** 允许传送到达的候选普通房间列表（不包含本传送室自身）. */
    private final List<Room> destinations;
    /** 用于随机挑选目标房间的随机数生成器，支持测试注入以实现确定性结果. */
    private final Random random;

    /**
     * 使用默认随机数生成器构造传送室实例.
     *
     * @param description  传送室的文字描述.
     * @param destinations 候选传送目标房间集合，过滤自身后至少应包含一个普通房间.
     * @throws IllegalArgumentException 当描述为空或候选房间集合无效时抛出.
     */
    public TransporterRoom(String description, List<Room> destinations) {
        this(description, destinations, new Random());
    }

    /**
     * 使用可注入的随机数生成器构造传送室实例，便于编写确定性单元测试.
     *
     * @param description  传送室的文字描述.
     * @param destinations 候选传送目标房间集合，过滤自身后至少应包含一个普通房间.
     * @param random       随机数生成器实例，不可为 {@code null}.
     * @throws IllegalArgumentException 当参数为空或有效目标房间列表为空时抛出.
     */
    public TransporterRoom(String description, List<Room> destinations, Random random) {
        super(description);
        if (destinations == null) {
            throw new IllegalArgumentException("Destination room list must not be null.");
        }
        if (random == null) {
            throw new IllegalArgumentException("Random must not be null.");
        }

        List<Room> validTargets = new ArrayList<>();
        for (Room candidate : destinations) {
            if (candidate != null && candidate != this && !(candidate instanceof TransporterRoom)) {
                validTargets.add(candidate);
            }
        }
        if (validTargets.isEmpty()) {
            throw new IllegalArgumentException("TransporterRoom requires at least one valid destination room.");
        }

        this.destinations = validTargets;
        this.random = random;
    }

    /**
     * 从候选目标房间列表中随机选择一个落点房间.
     *
     * @return 被选中的目标普通 {@link Room} 对象.
     */
    public Room selectRandomDestination() {
        int index = random.nextInt(destinations.size());
        return destinations.get(index);
    }

    /**
     * 获取所有候选传送目标房间的不可变列表视图.
     *
     * @return 不可变的候选目标房间列表.
     */
    public List<Room> getDestinations() {
        return Collections.unmodifiableList(destinations);
    }

    /**
     * 玩家进入传送室时触发的多态传送逻辑.
     *
     * <p>向游戏输出流打印传送提示，清空玩家之前的访问路径历史栈以防 {@code back} 循环传送，
     * 并将玩家当前房间直接切换至随机选出的目标普通房间。
     *
     * @param game 当前运行的游戏上下文对象，不可为 {@code null}.
     * @return 玩家最终被传送到达的目标 {@link Room} 实例.
     * @throws IllegalArgumentException 当 {@code game} 为 {@code null} 时抛出.
     */
    @Override
    public Room onEnter(Game game) {
        if (game == null) {
            throw new IllegalArgumentException("Game must not be null.");
        }
        Room destination = selectRandomDestination();
        game.getOutput().println(
                "You arrived " + getShortDescription()
                        + "! A swirling energy vortex teleports you to a random location.");
        game.getOutput().println(
                "Your previous travel history has been cleared by the teleportation.");
        game.getPlayer().clearHistory();
        game.getPlayer().setCurrentRoom(destination);
        return destination;
    }
}
