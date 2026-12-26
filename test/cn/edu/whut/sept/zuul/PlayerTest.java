package cn.edu.whut.sept.zuul;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link Player} 玩家实体类的单元测试类.
 *
 * <p>覆盖玩家初始化、多级 {@code back} 路径栈与起点边界、背包拾取/丢弃/全丢、
 * 不可拾取与超重拦截、负重上限增长及异常参数校验。
 *
 * @author World-of-Zuul Contributors
 * @version 2.0
 */
public class PlayerTest {

    /**
     * 构造测试类实例.
     */
    public PlayerTest() {
    }

    /**
     * 验证 {@link Player} 各类构造方法、默认值及非法参数防御校验.
     */
    @Test
    @DisplayName("Player 构造应初始化姓名、起点与负重上限，并拒绝非法参数")
    void playerConstructorsAndValidation() {
        Room start = new Room("at start");
        Player defaultPlayer = new Player(start);
        assertEquals(Player.DEFAULT_NAME, defaultPlayer.getName());
        assertSame(start, defaultPlayer.getCurrentRoom());
        assertEquals(Player.DEFAULT_MAX_WEIGHT, defaultPlayer.getMaxWeight());
        assertEquals(0, defaultPlayer.getCurrentWeight());
        assertEquals(Player.DEFAULT_MAX_WEIGHT, defaultPlayer.getRemainingCapacity());

        Player customPlayer = new Player("Alice", start, 15);
        assertEquals("Alice", customPlayer.getName());
        assertEquals(15, customPlayer.getMaxWeight());

        Player namedDefaultWeight = new Player("Bob", start);
        assertEquals("Bob", namedDefaultWeight.getName());
        assertEquals(Player.DEFAULT_MAX_WEIGHT, namedDefaultWeight.getMaxWeight());

        assertThrows(IllegalArgumentException.class, () -> new Player(null));
        assertThrows(IllegalArgumentException.class, () -> new Player(null, start));
        assertThrows(IllegalArgumentException.class, () -> new Player("  ", start));
        assertThrows(IllegalArgumentException.class, () -> new Player("Alice", start, 0));
        assertThrows(IllegalArgumentException.class, () -> new Player("Alice", start, -5));
    }

    /**
     * 验证移动、多级逐层回退至起点、起点边界返回 {@code null}、直接切换房间及清空历史栈行为.
     */
    @Test
    @DisplayName("Player 应支持多级 back 回退至起点并在起点边界安全返回 null")
    void movementAndMultiStepBacktracking() {
        Room r0 = new Room("in room 0");
        Room r1 = new Room("in room 1");
        Room r2 = new Room("in room 2");
        Room r3 = new Room("in room 3");

        Player player = new Player("Explorer", r0);
        assertFalse(player.canGoBack());
        assertEquals(0, player.getHistorySize());
        assertNull(player.goBack());

        player.moveTo(r1);
        player.moveTo(r2);
        player.moveTo(r3);
        assertSame(r3, player.getCurrentRoom());
        assertEquals(3, player.getHistorySize());
        assertTrue(player.canGoBack());

        assertSame(r2, player.goBack());
        assertSame(r1, player.goBack());
        assertSame(r0, player.goBack());
        assertSame(r0, player.getCurrentRoom());
        assertFalse(player.canGoBack());
        assertNull(player.goBack());

        // setCurrentRoom 不压入历史栈，clearHistory 清空全部历史
        player.moveTo(r1);
        player.setCurrentRoom(r2);
        assertEquals(1, player.getHistorySize());
        player.clearHistory();
        assertFalse(player.canGoBack());
        assertEquals(0, player.getHistorySize());

        assertThrows(IllegalArgumentException.class, () -> player.moveTo(null));
        assertThrows(IllegalArgumentException.class, () -> player.setCurrentRoom(null));
    }

    /**
     * 验证背包拾取、不可拾取拦截、满载边界与超重拦截、负重上限增长以及单丢/全丢转移逻辑.
     */
    @Test
    @DisplayName("Player 背包应正确处理拾取、超重拦截、负重增长以及 drop / drop all")
    void inventoryWeightLimitAndDropAll() {
        Room roomA = new Room("in room A");
        Room roomB = new Room("in room B");

        Item light = new Item("map", "a paper map", 2, true);
        Item medium = new Item("laptop", "a workstation laptop", 8, true);
        Item extra = new Item("book", "a thick book", 3, true);
        Item heavyStatue = new Item("statue", "a bronze statue", 50, false);

        roomA.addItem(light);
        roomA.addItem(medium);
        roomA.addItem(extra);
        roomA.addItem(heavyStatue);

        Player player = new Player("Carrier", roomA, 10);
        assertTrue(player.getCarriedItemsDescription().contains("0/10"));

        // 不可拾取物品被拦截并保留在房间中
        assertFalse(player.canCarry(null));
        assertFalse(player.canCarry(heavyStatue));
        assertNull(player.takeItem("statue"));
        assertSame(heavyStatue, roomA.getItem("statue"));

        // 拾取至恰好等于最大负重边界（2 + 8 = 10）
        assertSame(light, player.takeItem("MAP"));
        assertSame(medium, player.takeItem("laptop"));
        assertEquals(10, player.getCurrentWeight());
        assertEquals(0, player.getRemainingCapacity());
        assertNull(roomA.getItem("map"));
        assertSame(light, player.getCarriedItem("map"));

        // 超重拦截（10 + 3 > 10）
        assertFalse(player.canCarry(extra));
        assertNull(player.takeItem("book"));
        assertSame(extra, roomA.getItem("book"));
        assertEquals(2, player.getCarriedItems().size());
        assertThrows(UnsupportedOperationException.class, () -> player.getCarriedItems().add(extra));

        // 负重上限提升后可成功拾取原本超重的物品
        assertThrows(IllegalArgumentException.class, () -> player.increaseMaxWeight(0));
        assertThrows(IllegalArgumentException.class, () -> player.increaseMaxWeight(-3));
        player.increaseMaxWeight(10);
        assertEquals(20, player.getMaxWeight());
        assertSame(extra, player.takeItem("book"));
        assertEquals(13, player.getCurrentWeight());
        assertEquals(7, player.getRemainingCapacity());
        assertTrue(player.getCarriedItemsDescription().contains("13/20"));

        // 移动到 roomB 后单件丢弃与消耗移除
        player.moveTo(roomB);
        assertNull(player.dropItem("nonexistent"));
        assertSame(light, player.dropItem("MAP"));
        assertSame(light, roomB.getItem("map"));
        assertEquals(11, player.getCurrentWeight());

        // dropAllItems 将剩余物品全部转移至当前房间
        List<Item> droppedAll = player.dropAllItems();
        assertEquals(2, droppedAll.size());
        assertEquals(0, player.getCurrentWeight());
        assertTrue(player.getCarriedItems().isEmpty());
        assertEquals(3, roomB.getItems().size());
        assertTrue(player.dropAllItems().isEmpty());

        // 验证消耗移除（不放回房间）与空参数处理
        assertNull(player.getCarriedItem(null));
        assertNull(player.getCarriedItem("  "));
        assertNull(player.removeCarriedItem(null));
        assertNull(player.removeCarriedItem("  "));
        player.takeItem("map");
        assertSame(light, player.removeCarriedItem("map"));
        assertNull(roomB.getItem("map"));
        assertNull(player.getCarriedItem("map"));
    }
}
