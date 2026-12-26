package cn.edu.whut.sept.zuul;

import cn.edu.whut.sept.zuul.command.CommandHandler;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link Command}、{@link CommandWords} 与 {@link Parser} 的单元测试类.
 *
 * <p>验证命令数据封装、命令注册表顺序与校验、解析器分词及 EOF 健壮性，
 * 并通过动态注册自定义 {@link CommandHandler} 验证开闭原则（OCP）与零 {@code if-else} 命令分派。
 *
 * @author World-of-Zuul Contributors
 * @version 2.0
 */
public class CommandAndParserTest {

    /**
     * 构造测试类实例.
     */
    public CommandAndParserTest() {
    }

    /**
     * 验证 {@link Command} 在已知命令、未知命令及有无第二参数时的状态方法行为.
     */
    @Test
    @DisplayName("Command 应正确区分已知/未知命令及第二参数")
    void commandStateAndGetters() {
        Command goEast = new Command("go", "east");
        assertFalse(goEast.isUnknown());
        assertTrue(goEast.hasSecondWord());
        assertEquals("go", goEast.getCommandWord());
        assertEquals("east", goEast.getSecondWord());

        Command lookOnly = new Command("look", null);
        assertFalse(lookOnly.isUnknown());
        assertFalse(lookOnly.hasSecondWord());
        assertEquals("look", lookOnly.getCommandWord());
        assertNull(lookOnly.getSecondWord());

        Command unknown = new Command(null, "north");
        assertTrue(unknown.isUnknown());
        assertTrue(unknown.hasSecondWord());
        assertNull(unknown.getCommandWord());
        assertEquals("north", unknown.getSecondWord());
    }

    /**
     * 验证 {@link CommandWords} 默认注册表按固定顺序注册全部 9 条内置命令，且纯数据返回不依赖标准输出.
     */
    @Test
    @DisplayName("CommandWords 默认应按顺序注册全部 9 条内置命令并返回纯字符串列表")
    void commandWordsDefaultsAndOrder() {
        CommandWords words = new CommandWords();

        assertEquals("go quit help look back take drop items eat", words.getCommandList());
        assertTrue(words.isCommand("go"));
        assertTrue(words.isCommand("eat"));
        assertFalse(words.isCommand("fly"));
        assertFalse(words.isCommand(null));

        assertNotNull(words.getHandler("go"));
        assertNotNull(words.getHandler("back"));
        assertNull(words.getHandler("fly"));
        assertNull(words.getHandler(null));

        Set<String> names = words.getCommandNames();
        assertEquals(9, names.size());
        assertThrows(UnsupportedOperationException.class, () -> names.add("hack"));
    }

    /**
     * 验证空注册表构造、动态注册、覆盖注册以及非法参数防御校验.
     */
    @Test
    @DisplayName("CommandWords 应支持空注册表、动态注册与非法参数拦截")
    void commandWordsEmptyAndValidation() {
        CommandWords empty = new CommandWords(false);
        assertEquals("", empty.getCommandList());
        assertFalse(empty.isCommand("go"));

        CommandHandler customHandler = (game, cmd) -> false;
        empty.registerCommand("ping", customHandler);
        assertTrue(empty.isCommand("ping"));
        assertEquals("ping", empty.getCommandList());
        assertEquals(customHandler, empty.getHandler("ping"));

        assertThrows(IllegalArgumentException.class, () -> empty.registerCommand(null, customHandler));
        assertThrows(IllegalArgumentException.class, () -> empty.registerCommand("   ", customHandler));
        assertThrows(IllegalArgumentException.class, () -> empty.registerCommand("test", null));
    }

    /**
     * 验证通过 {@link Game#registerCommand(String, CommandHandler)} 动态扩展新命令时，
     * 无需修改 {@link Game#processCommand(Command)} 即满足开闭原则（OCP）.
     */
    @Test
    @DisplayName("动态注册新命令应直接生效，验证命令模式与开闭原则（OCP）")
    void dynamicCommandRegistrationSatisfiesOcp() {
        ByteArrayInputStream input = new ByteArrayInputStream(
                "ping world\nhelp\nquit\n".getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outputBuffer = new ByteArrayOutputStream();
        PrintStream output = new PrintStream(outputBuffer, true, StandardCharsets.UTF_8);

        Game game = new Game(input, output, new Random(1L));
        AtomicBoolean invoked = new AtomicBoolean(false);
        game.registerCommand("ping", (ctx, cmd) -> {
            invoked.set(true);
            ctx.getOutput().println("PONG: " + cmd.getSecondWord());
            return false;
        });

        assertTrue(game.getCommandWords().isCommand("ping"));
        assertTrue(game.getParser().getCommandList().contains("ping"));

        game.play();

        assertTrue(invoked.get());
        String transcript = outputBuffer.toString(StandardCharsets.UTF_8);
        assertTrue(transcript.contains("PONG: world"));
        assertTrue(transcript.contains("go quit help look back take drop items eat ping"));
    }

    /**
     * 验证 {@link Parser} 对单词、双词、多词、未知词、空行以及 EOF 输入流的处理逻辑.
     */
    @Test
    @DisplayName("Parser 应正确解析各类命令行输入并在 EOF 时安全返回 null")
    void parserHandlesVariousInputsAndEof() {
        String script = "go east ignoredExtra\n"
                + "   look   \n"
                + "unknowncmd arg1\n"
                + "   \n";
        ByteArrayInputStream input = new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream promptBuffer = new ByteArrayOutputStream();
        PrintStream promptOut = new PrintStream(promptBuffer, true, StandardCharsets.UTF_8);

        Parser parser = new Parser(new CommandWords(), input, promptOut);

        Command first = parser.getCommand();
        assertNotNull(first);
        assertFalse(first.isUnknown());
        assertEquals("go", first.getCommandWord());
        assertEquals("east", first.getSecondWord());

        Command second = parser.getCommand();
        assertNotNull(second);
        assertEquals("look", second.getCommandWord());
        assertNull(second.getSecondWord());

        Command third = parser.getCommand();
        assertNotNull(third);
        assertTrue(third.isUnknown());
        assertEquals("arg1", third.getSecondWord());

        Command blank = parser.getCommand();
        assertNotNull(blank);
        assertTrue(blank.isUnknown());
        assertNull(blank.getSecondWord());

        // EOF 不应抛出 NoSuchElementException，而应返回 null
        assertNull(parser.getCommand());
    }

    /**
     * 验证 {@link Parser} 构造方法对空依赖参数的防御性检查.
     */
    @Test
    @DisplayName("Parser 构造方法在传入 null 参数时应抛出 IllegalArgumentException")
    void parserRejectsNullDependencies() {
        ByteArrayInputStream input = new ByteArrayInputStream(new byte[0]);
        PrintStream output = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        CommandWords words = new CommandWords();

        assertThrows(IllegalArgumentException.class, () -> new Parser((ByteArrayInputStream) null));
        assertThrows(IllegalArgumentException.class, () -> new Parser(null, input, output));
        assertThrows(IllegalArgumentException.class, () -> new Parser(words, null, output));
        assertThrows(IllegalArgumentException.class, () -> new Parser(words, input, null));
    }
}
