package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link Item}、{@link Room} 与 {@link TransporterRoom} 的单元测试类.
 *
 * <p>验证物品值对象语义、房间出口字母序与不可变视图、任意数量物品的增删与总重统计，
 * 以及传送室的确定性传送、多目标随机分布和多态进入行为。
 *
 * @author World-of-Zuul Contributors
 * @version 2.0
 */
public class RoomAndItemTest {

    /**
     * 构造测试类实例.
     */
    public RoomAndItemTest() {
    }

    /**
     * 验证 {@link Item} 的属性访问、零重量支持、字符串表示及值相等性语义.
     */
    @Test
    @DisplayName("Item 应正确维护属性、toString、equals 与 hashCode，并拦截非法参数")
    void itemModelAndValidation() {
        Item key = new Item("key", "a silver key", 1);
        Item keyCopy = new Item("key", "a silver key", 1, true);
        Item feather = new Item("feather", "a weightless feather", 0, true);
        Item statue = new Item("statue", "a stone statue", 50, false);

        assertEquals("key", key.getName());
        assertEquals("a silver key", key.getDescription());
        assertEquals(1, key.getWeight());
        assertTrue(key.canBePickedUp());
        assertEquals(0, feather.getWeight());
        assertFalse(statue.canBePickedUp());

        assertEquals(key, keyCopy);
        assertEquals(key.hashCode(), keyCopy.hashCode());
        assertNotEquals(key, statue);
        assertNotEquals(key, "key");

        assertEquals("key (a silver key, weight: 1)", key.toString());
        assertEquals("statue (a stone statue, weight: 50, immovable)", statue.toString());

        assertThrows(IllegalArgumentException.class, () -> new Item(null, "desc", 1));
        assertThrows(IllegalArgumentException.class, () -> new Item("  ", "desc", 1));
        assertThrows(IllegalArgumentException.class, () -> new Item("book", null, 1));
        assertThrows(IllegalArgumentException.class, () -> new Item("book", " ", 1));
        assertThrows(IllegalArgumentException.class, () -> new Item("book", "desc", -1));
    }

    /**
     * 验证 {@link Room} 出口按字母顺序输出、视图不可变以及非法参数拦截.
     */
    @Test
    @DisplayName("Room 出口应按字母顺序稳定输出并拒绝非法配置")
    void roomExitsOrderingAndValidation() {
        Room center = new Room("in the central hall");
        Room north = new Room("in the north wing");
        Room east = new Room("in the east wing");
        Room west = new Room("in the west wing");

        center.setExit("west", west);
        center.setExit("north", north);
        center.setExit("east", east);

        assertEquals("Exits: east north west", center.getExitString());
        assertSame(north, center.getExit("north"));
        assertNull(center.getExit("south"));
        assertNull(center.getExit(null));
        assertThrows(UnsupportedOperationException.class, () -> center.getExits().put("south", north));

        assertThrows(IllegalArgumentException.class, () -> new Room(null));
        assertThrows(IllegalArgumentException.class, () -> new Room("  "));
        assertThrows(IllegalArgumentException.class, () -> center.setExit(null, north));
        assertThrows(IllegalArgumentException.class, () -> center.setExit(" ", north));
        assertThrows(IllegalArgumentException.class, () -> center.setExit("south", null));
        assertThrows(IllegalArgumentException.class, () -> center.onEnter(null));
    }

    /**
     * 验证 {@link Room} 支持任意数量物品的添加、大小写不敏感查询与移除、总重量计算及描述生成.
     */
    @Test
    @DisplayName("Room 应支持任意数量物品增删、总重统计以及空房间总重为 0 的描述输出")
    void roomItemsManagementAndTotalWeight() {
        Room room = new Room("in a storage room");
        assertEquals(0, room.getTotalItemWeight());
        assertTrue(room.getItems().isEmpty());
        assertTrue(room.getItemsDescription().contains("total weight: 0"),
                "Empty room items description should report total weight: 0");

        Item book = new Item("book", "an old book", 3, true);
        Item lamp = new Item("lamp", "a brass lamp", 4, true);
        Item desk = new Item("desk", "an oak desk", 25, false);

        room.addItem(book);
        room.addItem(lamp);
        room.addItem(desk);

        assertEquals(3, room.getItems().size());
        assertEquals(32, room.getTotalItemWeight());
        assertSame(book, room.getItem("BOOK"));
        assertNull(room.getItem("missing"));
        assertNull(room.getItem(null));
        assertNull(room.getItem("   "));
        assertThrows(UnsupportedOperationException.class, () -> room.getItems().add(book));
        assertThrows(IllegalArgumentException.class, () -> room.addItem(null));

        String longDesc = room.getLongDescription();
        assertTrue(longDesc.contains("You are in a storage room."));
        assertTrue(longDesc.contains("Items (total weight: 32):"));
        assertTrue(longDesc.contains("book (an old book, weight: 3)"));
        assertTrue(longDesc.contains("desk (an oak desk, weight: 25, immovable)"));

        Item removed = room.removeItem("LAMP");
        assertSame(lamp, removed);
        assertEquals(28, room.getTotalItemWeight());
        assertNull(room.removeItem("lamp"));
        assertNull(room.removeItem(null));
    }

    /**
     * 验证 {@link TransporterRoom} 过滤无效目标、确定性随机传送、多目标随机分布及多态 {@code onEnter} 行为.
     */
    @Test
    @DisplayName("TransporterRoom 应实现确定性与多目标随机传送，并在进入时清空路径历史")
    void transporterRoomDeterministicRandomAndPolymorphicEnter() {
        Room r1 = new Room("in room one");
        Room r2 = new Room("in room two");
        Room r3 = new Room("in room three");
        List<Room> baseTargets = Arrays.asList(r1, r2, r3);

        TransporterRoom otherTeleporter = new TransporterRoom("in another teleporter", baseTargets, new Random(1L));
        List<Room> mixedTargets = Arrays.asList(null, r1, otherTeleporter, r2, r3);

        // 验证构造时自动过滤 null 与其他 TransporterRoom
        TransporterRoom teleporter = new TransporterRoom("in the portal room", mixedTargets, new Random(42L));
        assertTrue(teleporter instanceof Room);
        assertEquals(3, teleporter.getDestinations().size());
        assertFalse(teleporter.getDestinations().contains(otherTeleporter));
        assertThrows(UnsupportedOperationException.class, () -> teleporter.getDestinations().add(r1));

        // 相同种子应产生完全一致的确定性传送序列
        TransporterRoom mirror = new TransporterRoom("in the portal room", baseTargets, new Random(42L));
        Set<Room> visited = new HashSet<>();
        for (int i = 0; i < 30; i++) {
            Room expected = mirror.selectRandomDestination();
            Room actual = teleporter.selectRandomDestination();
            assertSame(expected, actual);
            visited.add(actual);
        }
        assertEquals(3, visited.size(), "Multiple draws should cover all candidate rooms");

        // 验证非法参数拦截
        assertThrows(IllegalArgumentException.class, () -> new TransporterRoom("bad", null, new Random(1L)));
        assertThrows(IllegalArgumentException.class, () -> new TransporterRoom("bad", baseTargets, null));
        assertThrows(IllegalArgumentException.class,
                () -> new TransporterRoom("bad", Collections.emptyList(), new Random(1L)));
        assertThrows(IllegalArgumentException.class,
                () -> new TransporterRoom("bad", Collections.singletonList(otherTeleporter), new Random(1L)));
        assertThrows(IllegalArgumentException.class, () -> teleporter.onEnter(null));

        // 验证通过 Room 多态引用调用 onEnter(Game) 时清空历史栈并落点至有效普通房间
        ByteArrayOutputStream outputBuffer = new ByteArrayOutputStream();
        Game game = new Game(
                new ByteArrayInputStream(new byte[0]),
                new PrintStream(outputBuffer, true, StandardCharsets.UTF_8),
                new Random(7L));
        game.getPlayer().moveTo(r1);
        assertTrue(game.getPlayer().canGoBack());

        Room polymorphicRef = teleporter;
        Room landed = polymorphicRef.onEnter(game);
        assertTrue(baseTargets.contains(landed));
        assertSame(landed, game.getPlayer().getCurrentRoom());
        assertFalse(game.getPlayer().canGoBack());
        String log = outputBuffer.toString(StandardCharsets.UTF_8);
        assertTrue(log.contains("teleports you to a random location"));
    }
}
