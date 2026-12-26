package cn.edu.whut.sept.zuul;

import cn.edu.whut.sept.zuul.command.EatCommand;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link Game} 与全部游戏命令的端到端集成测试类.
 *
 * <p>通过注入 {@link ByteArrayInputStream}、{@link PrintStream} 与固定种子 {@link Random}，
 * 完整覆盖 {@code help}、{@code go}、{@code look}、{@code back}、{@code take}、{@code drop}、
 * {@code drop all}、{@code items}、{@code eat cookie}、{@code quit}、传送室随机传送以及
 * 全部异常与反向输入场景。
 *
 * @author World-of-Zuul Contributors
 * @version 2.0
 */
public class GameCommandsIntegrationTest {

    /**
     * 构造测试类实例.
     */
    public GameCommandsIntegrationTest() {
    }

    /**
     * 辅助方法：使用给定命令脚本与固定随机种子创建并运行一局完整游戏.
     *
     * @param commands 以换行分隔的命令脚本字符串.
     * @param seed     注入 {@link Random} 的确定性种子.
     * @return 包含游戏实例与完整文本输出记录的运行结果对象.
     */
    private GameRun runSession(String commands, long seed) {
        ByteArrayInputStream input = new ByteArrayInputStream(commands.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream output = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        Game game = new Game(input, output, new Random(seed));
        game.play();
        return new GameRun(game, buffer.toString(StandardCharsets.UTF_8));
    }

    /**
     * 验证 {@link Game} 构造方法与 {@link Game#enterRoom(Room)} 对空参数的防御性检查.
     */
    @Test
    @DisplayName("Game 构造方法与 enterRoom 应拒绝 null 参数")
    void gameRejectsNullParameters() {
        ByteArrayInputStream input = new ByteArrayInputStream(new byte[0]);
        PrintStream output = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        Random random = new Random(1L);

        assertThrows(IllegalArgumentException.class, () -> new Game(null, output, random));
        assertThrows(IllegalArgumentException.class, () -> new Game(input, null, random));
        assertThrows(IllegalArgumentException.class, () -> new Game(input, output, null));

        Game game = new Game(input, output, random);
        assertThrows(IllegalArgumentException.class, () -> game.enterRoom(null));
    }

    /**
     * 验证 {@code help}、{@code look}、{@code go}、{@code back} 多级回退及各类异常/反向输入.
     */
    @Test
    @DisplayName("端到端验证 help、look、go、back 多级回退及反向错误提示")
    void helpLookGoBackAndErrorPaths() {
        String script = String.join("\n",
                "help",
                "dance",
                "   ",
                "go",
                "go north",
                "look",
                "look map",
                "look ghost",
                "back north",
                "back",
                "go south",
                "go east",
                "back",
                "back",
                "back",
                "quit now",
                "quit") + "\n";

        GameRun run = runSession(script, 42L);
        String out = run.output;

        assertTrue(out.contains("Welcome to the World of Zuul!"));
        assertTrue(out.contains("go quit help look back take drop items eat"));
        assertTrue(out.contains("I don't know what you mean..."));
        assertTrue(out.contains("Go where?"));
        assertTrue(out.contains("There is no door!"));
        assertTrue(out.contains("You inspect: map (a folded campus map, weight: 1)"));
        assertTrue(out.contains("There is no 'ghost' here to look at."));
        assertTrue(out.contains("Back where? Just type 'back' without extra arguments."));
        assertTrue(out.contains("You cannot go back any further; there is no previous room in history."));
        assertTrue(out.contains("You are in a computing lab."));
        assertTrue(out.contains("You are in the computing admin office."));
        assertTrue(out.contains("You return to the previous room."));
        assertTrue(out.contains("Quit what?"));
        assertTrue(out.contains("Thank you for playing.  Good bye."));

        // 回退两步后应准确回到起点 outside 且历史栈为空
        assertEquals("outside the main entrance of the university",
                run.game.getPlayer().getCurrentRoom().getShortDescription());
        assertFalse(run.game.getPlayer().canGoBack());
    }

    /**
     * 验证 {@code take}、{@code drop}、{@code drop all}、{@code items} 的全流程与全部边界错误提示.
     */
    @Test
    @DisplayName("端到端验证 take、drop、drop all、items 及超重/不可拾取/空房间场景")
    void takeDropItemsAndWeightLimits() {
        // 寻找使 cookie 不在 pub 中的种子，便于将 pub 内物品全部拾取以验证空房间 items 输出
        long seed = findSeedWhereCookieRoomIsNot(2);

        String script = String.join("\n",
                "take",
                "take ghost",
                "take statue",
                "drop",
                "drop ghost",
                "drop all",
                "items extra",
                "go west",
                "take mug",
                "take snack",
                "items",
                "go east",
                "go south",
                "take laptop",
                "go east",
                "take textbook",
                "drop snack",
                "take textbook",
                "drop all",
                "items",
                "quit") + "\n";

        GameRun run = runSession(script, seed);
        String out = run.output;

        assertTrue(out.contains("Take what? Usage: take <item-name>"));
        assertTrue(out.contains("There is no 'ghost' in this room."));
        assertTrue(out.contains("You cannot pick up 'statue'; it is immovable."));
        assertTrue(out.contains("Drop what? Usage: drop <item-name> or drop all"));
        assertTrue(out.contains("You are not carrying 'ghost'."));
        assertTrue(out.contains("You are not carrying any items to drop."));
        assertTrue(out.contains("The 'items' command does not take arguments. Just type 'items'."));

        // pub 被拿空后，items 应明确打印房间总重 0 与玩家背包总重 3/10
        assertTrue(out.contains("Room: in the campus pub"));
        assertTrue(out.contains("Items (total weight: 0): none"));
        assertTrue(out.contains("Carried items (total weight: 3/10):"));

        // 负重 9/10 时拾取重量为 5 的 textbook 应触发超重拦截
        assertTrue(out.contains("Too heavy! Cannot pick up 'textbook' (weight: 5). Current load: 9/10."));
        // 丢弃 snack（重量 1）后仍为 8/10，继续尝试拾取 textbook（5）依然超重（8+5>10）
        assertTrue(out.contains("Too heavy! Cannot pick up 'textbook' (weight: 5). Current load: 8/10."));
        // drop all 将剩余 2 件物品（mug 与 laptop）全部丢弃在 office 中
        assertTrue(out.contains("You dropped all 2 item(s) into the room. Current load: 0/10."));
        assertEquals(0, run.game.getPlayer().getCurrentWeight());
        assertNotNull(run.game.getPlayer().getCurrentRoom().getItem("mug"));
        assertNotNull(run.game.getPlayer().getCurrentRoom().getItem("laptop"));
    }

    /**
     * 验证从房间地面直接食用 {@code eat cookie}（含背包满载场景）以及反向错误提示，并验证负重上限提升后可拾取重物.
     */
    @Test
    @DisplayName("端到端验证直接食用地面魔法饼干提升负重上限并突破原负重限制")
    void eatCookieFromRoomFloorIncreasesCapacity() {
        // 找到让 cookie 精确落在 office（index 4）的确定性种子
        long seed = findSeedForCookieRoomIndex(4);

        // 先在 pub 拿 mug(2)+snack(1)，在 lab 拿 laptop(6)，在 outside 拿 map(1) -> 总重 10/10 满载！
        // 然后进入 office：无法拾取 textbook(5)，但可直接 eat cookie（地面食用）提升上限到 20，再成功拾取 textbook(5)
        String script = String.join("\n",
                "eat",
                "eat map",
                "eat cookie",
                "take map",
                "go west",
                "take mug",
                "take snack",
                "go east",
                "go south",
                "take laptop",
                "go east",
                "take textbook",
                "eat COOKIE",
                "take textbook",
                "items",
                "quit") + "\n";

        GameRun run = runSession(script, seed);
        String out = run.output;

        assertTrue(out.contains("Eat what? Usage: eat cookie"));
        assertTrue(out.contains("You cannot eat 'map'. Only a magic 'cookie' can be eaten."));
        assertTrue(out.contains("There is no magic cookie here or in your inventory."));
        assertTrue(out.contains("Too heavy! Cannot pick up 'textbook' (weight: 5). Current load: 10/10."));
        assertTrue(out.contains("You ate the magic cookie! Your carrying capacity increased by "
                + EatCommand.COOKIE_CAPACITY_BONUS + " to 20."));
        assertTrue(out.contains("You picked up: textbook"));
        assertTrue(out.contains("Carried items (total weight: 15/20):"));
        assertEquals(20, run.game.getPlayer().getMaxWeight());
        assertEquals(15, run.game.getPlayer().getCurrentWeight());
        assertNull(run.game.getCookieRoom().getItem(EatCommand.MAGIC_COOKIE_NAME));
    }

    /**
     * 验证拾取魔法饼干随身携带到其他房间后再执行 {@code eat cookie} 消耗背包饼干并减少当前负重.
     */
    @Test
    @DisplayName("端到端验证拾取并随身携带魔法饼干后从背包食用")
    void eatCookieFromInventoryConsumesWeightAndBoostsMax() {
        // 找到让 cookie 精确落在起点 outside（index 0）的确定性种子
        long seed = findSeedForCookieRoomIndex(0);

        String script = String.join("\n",
                "take cookie",
                "go east",
                "eat cookie",
                "items",
                "quit") + "\n";

        GameRun run = runSession(script, seed);
        String out = run.output;

        assertTrue(out.contains("You picked up: cookie"));
        assertTrue(out.contains("You ate the magic cookie! Your carrying capacity increased by 10 to 20."));
        assertTrue(out.contains("Carried items (total weight: 0/20): none"));
        assertEquals(20, run.game.getPlayer().getMaxWeight());
        assertEquals(0, run.game.getPlayer().getCurrentWeight());
        assertNull(run.game.getPlayer().getCarriedItem(EatCommand.MAGIC_COOKIE_NAME));
    }

    /**
     * 验证进入 {@link TransporterRoom} 后的确定性随机传送、清空历史栈防循环以及传送后继续探索与回退行为.
     */
    @Test
    @DisplayName("端到端验证进入传送室自动传送、清空历史栈以及传送后正常移动与回退")
    void transporterRoomEndToEndAndHistoryReset() {
        long seed = 100L;
        Random probe = new Random(seed);
        // 第一次 nextInt(5) 用于 placeMagicCookie()，第二次 nextInt(5) 用于 TransporterRoom.selectRandomDestination()
        probe.nextInt(5);
        int expectedLandingIndex = probe.nextInt(5);

        String script = String.join("\n",
                "go south",
                "go south",
                "back",
                "quit") + "\n";

        GameRun run = runSession(script, seed);
        String out = run.output;

        Room expectedLanding = run.game.getRooms().get(expectedLandingIndex);
        assertSame(expectedLanding, run.game.getPlayer().getCurrentRoom());
        assertFalse(run.game.getPlayer().canGoBack());
        assertTrue(out.contains("in a mysterious teleportation chamber"));
        assertTrue(out.contains("A swirling energy vortex teleports you to a random location."));
        assertTrue(out.contains("Your previous travel history has been cleared by the teleportation."));
        assertTrue(out.contains("You cannot go back any further; there is no previous room in history."));
        assertTrue(out.contains("You are " + expectedLanding.getShortDescription() + "."));
    }

    /**
     * 验证输入流提前 EOF（未输入 {@code quit}）时 {@link Game#play()} 安全退出且不抛出异常.
     */
    @Test
    @DisplayName("输入流遇到 EOF 时 Game.play 应优雅结束而不抛出异常")
    void gamePlayExitsGracefullyOnEof() {
        GameRun run = runSession("look\ngo east\n", 12L);
        assertEquals("in a lecture theater",
                run.game.getPlayer().getCurrentRoom().getShortDescription());
        assertTrue(run.output.contains("Thank you for playing.  Good bye."));
    }

    /**
     * 验证 {@link Game#processCommand(Command)} 直接接收 {@code null} 或未注册命令词时的安全处理.
     */
    @Test
    @DisplayName("Game.processCommand 应对 null 或未注册命令安全输出错误提示")
    void processCommandHandlesNullAndUnregisteredCommand() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        Game game = new Game(
                new ByteArrayInputStream(new byte[0]),
                new PrintStream(buffer, true, StandardCharsets.UTF_8),
                new Random(1L));

        assertFalse(game.processCommand(null));
        assertFalse(game.processCommand(new Command("unregistered", null)));
        String out = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(out.contains("I don't know what you mean..."));
    }

    /**
     * 查找能使 {@code new Random(seed).nextInt(5)} 返回指定房间下标的最小非负种子.
     *
     * @param desiredIndex 期望放置魔法饼干的普通房间下标（0~4）.
     * @return 匹配的确定性随机种子.
     */
    private long findSeedForCookieRoomIndex(int desiredIndex) {
        for (long seed = 0; seed < 10_000L; seed++) {
            if (new Random(seed).nextInt(5) == desiredIndex) {
                return seed;
            }
        }
        throw new IllegalStateException("Unable to find seed for index " + desiredIndex);
    }

    /**
     * 查找能使 {@code new Random(seed).nextInt(5)} 不等于指定下标的确定性随机种子.
     *
     * @param excludedIndex 需避开的普通房间下标（0~4）.
     * @return 匹配的确定性随机种子.
     */
    private long findSeedWhereCookieRoomIsNot(int excludedIndex) {
        for (long seed = 0; seed < 10_000L; seed++) {
            if (new Random(seed).nextInt(5) != excludedIndex) {
                return seed;
            }
        }
        throw new IllegalStateException("Unable to find seed excluding index " + excludedIndex);
    }

    /**
     * 封装单次端到端游戏运行后的游戏上下文与捕获的标准输出文本.
     */
    private static final class GameRun {
        /** 运行结束后的游戏实例. */
        private final Game game;
        /** 运行过程中输出到注入流的全部文本. */
        private final String output;

        /**
         * 构造游戏运行结果容器.
         *
         * @param game   游戏实例.
         * @param output 完整输出文本.
         */
        private GameRun(Game game, String output) {
            this.game = game;
            this.output = output;
        }
    }
}
