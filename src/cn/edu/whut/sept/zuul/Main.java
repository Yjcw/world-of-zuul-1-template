package cn.edu.whut.sept.zuul;

/**
 * “World-of-Zuul”文本冒险游戏的启动入口类.
 *
 * <p>该类负责实例化 {@link Game} 主控对象并启动交互式游戏循环。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Main {

    /**
     * 私有构造方法，防止工具入口类被外部实例化.
     */
    private Main() {
    }

    /**
     * 应用程序主入口方法.
     *
     * <p>创建默认配置的游戏实例并进入主命令处理循环，直至玩家退出游戏。
     *
     * @param args 命令行启动参数（当前版本未使用）.
     */
    public static void main(String[] args) {
        // 创建游戏实例并启动主循环
        Game game = new Game();
        game.play();
    }
}
