# 软件工程实训任务一项目报告：World-of-Zuul 代码规范标注、架构重构与功能扩充

| 项目属性 | 详细信息 |
| :--- | :--- |
| 项目名称 | World-of-Zuul 文本冒险游戏（软件工程实训任务一） |
| 仓库路径 | `world-of-zuul-1-template`（`README.md` 同级根目录） |
| 代码基线与演进 | 初始基线 `9c68839` 至完整交付 `v2.0-release`（`bae5adb`）与报告里程碑 `v2.1-report` |
| 核心技术栈 | Java 17（OpenJDK `24.0.2+12-54`，`--release 17`）、Maven、JUnit 5、GitHub Actions |
| 质量门禁状态 | 主源码与测试编译 0 错误、Javadoc `-Xdoclint:all` 0 错误 0 警告、21/21 单元测试 100% 通过 |

## 一、实训概述与开发环境

### 1.1 任务背景与实训目标

“World of Zuul”是经典软件工程教材 *Objects First with Java* 第 7 章（《类的设计》）中的教学样例工程，呈现了一个命令行交互式校园文本冒险游戏的早期原型。本次实训严格围绕 `README.md` 的五项任务要求与三项任务输出展开，旨在通过完整的小型软件维护与演进周期，达成以下目标：

1. **理解代码结构与设计质量**：精读原始 6 个类源码，绘制原始工程 UML 类图与交互时序图，结合面向对象设计原则（低耦合、高内聚、封装、责任驱动设计、开闭原则与 UI/逻辑分离）系统性诊断代码缺陷。
2. **落地代码规范与全层次标注**：依据 Javadoc 规范对包、类、接口、字段、构造方法、方法（含 `@param`、`@return`、`@throws`）及关键代码段进行完整中文标注，统一代码风格并兼容 `github/super-linter` 静态规范门禁。
3. **实施模块化架构重构**：重点解决 `Game.processCommand()` 中 `if-else` 命令分派臃肿及隐性耦合问题，引入**命令模式 + 命令注册表**架构，并同步完成玩家实体抽离、UI/IO 解耦、依赖注入、资源泄漏修复与边界防御增强。
4. **完成五项高扩展性功能扩充**：依次落地房间任意数量物品与 `look` 命令、单步与多级 `back` 命令、独立 `Player` 背包负重与 `take`/`drop`/`drop all`/`items`/`eat cookie` 机制，以及基于多态钩子的随机传送房间 `TransporterRoom`。
5. **建立自动化测试与规范 Git 演进**：引入 Maven 构建配置、JUnit 5 单元与端到端集成测试套件以及 GitHub Actions CI 工作流，全程以 GitHub Flow 分支模型与 Conventional Commits 记录演进历程。

### 1.2 开发环境与工具链配置

| 工具 / 组件 | 版本与配置 | 在本实训中的作用 |
| :--- | :--- | :--- |
| JDK | OpenJDK `24.0.2+12-54`，编译目标 `--release 17` | 编译主源码与测试源码、运行控制台游戏及执行 `javadoc -private -Xdoclint:all` 严格文档检查 |
| 构建管理 | Maven `pom.xml`（兼容原有 `src/` 与 `test/` 目录） | 统一管理编码（UTF-8）、Java 17 编译、`maven-surefire-plugin 3.2.5` 与 `maven-javadoc-plugin 3.6.3` |
| 单元测试框架 | JUnit Jupiter `5.10.2`（`pom.xml`）/ 本地运行 `5.14.4` | 编写并执行 4 个测试类共 21 个单元测试与端到端集成测试，驱动缺陷发现与回归验证 |
| 持续集成与规范检查 | `.github/workflows/ci.yml` 与 `.github/workflows/linter.yml`（`github/super-linter@v4`） | 自动执行构建、单元测试、Javadoc 生成及多语言代码/配置/Markdown 静态规范检查 |
| 版本控制 | Git（本地分支管理与语义化 Annotated Tag） | 采用特性分支开发、Conventional Commits 提交与 `--no-ff` 合并策略维护可追溯历史 |
| 文档与建模 | Markdown + Mermaid | 编写结构化实训报告并绘制原始与重构后 UML 类图及核心时序图 |

### 1.3 最终工程目录结构

在保持原有 `src/` 目录约定兼容的基础上，工程扩展了命令处理器子包 `command/`、测试目录 `test/`、Maven 构建文件 `pom.xml`、持续集成工作流 `ci.yml` 及项目报告 `REPORT.md`，完整目录树如下：

```text
world-of-zuul-1-template/
├── .github/
│   └── workflows/
│       ├── ci.yml                              # Maven 构建、单元测试与 Javadoc 校验工作流
│       └── linter.yml                          # github/super-linter@v4 静态规范工作流
├── .gitignore                                  # 忽略 IDE、target/、docs/ 与 *.class 产物
├── pom.xml                                     # Maven 项目配置（Java 17 + JUnit 5 + Javadoc）
├── README.md                                   # 实训任务说明文档
├── REPORT.md                                   # 本实训任务完整项目报告
├── src/
│   └── cn/edu/whut/sept/zuul/
│       ├── package-info.java                   # 核心包级 Javadoc 文档
│       ├── Main.java                           # 程序唯一静态入口
│       ├── Game.java                           # 游戏主控类、地图初始化与依赖注入容器
│       ├── Player.java                         # 独立玩家实体（位置、历史栈、背包与负重上限）
│       ├── Room.java                           # 迷宫房间实体（有序出口、任意物品、onEnter 钩子）
│       ├── TransporterRoom.java                # 随机传送室（继承 Room 并重写 onEnter）
│       ├── Item.java                           # 不可变物品值对象（名称、描述、重量、可拾取性）
│       ├── Parser.java                         # 命令行解析器（try-with-resources 与 EOF 防护）
│       ├── Command.java                        # 已解析命令 DTO
│       ├── CommandWords.java                   # 命令注册表（LinkedHashMap<String, CommandHandler>）
│       └── command/
│           ├── package-info.java               # 命令子包级 Javadoc 文档
│           ├── CommandHandler.java             # 命令处理器函数式接口
│           ├── GoCommand.java                  # go 移动命令
│           ├── QuitCommand.java                # quit 退出命令
│           ├── HelpCommand.java                # help 帮助命令
│           ├── LookCommand.java                # look 观察房间或指定物品命令
│           ├── BackCommand.java                # back 多级回退命令
│           ├── TakeCommand.java                # take 拾取物品命令
│           ├── DropCommand.java                # drop 单件丢弃与 drop all 全部丢弃命令
│           ├── ItemsCommand.java               # items 房间与背包物品及总重清点命令
│           └── EatCommand.java                 # eat cookie 食用魔法饼干提升负重命令
└── test/
    └── cn/edu/whut/sept/zuul/
        ├── CommandAndParserTest.java           # 命令模型、注册表 OCP 与解析器单元测试（6 用例）
        ├── RoomAndItemTest.java                # 物品、房间出口/物品及传送室单元测试（4 用例）
        ├── PlayerTest.java                     # 玩家移动、多级回退与背包负重单元测试（3 用例）
        └── GameCommandsIntegrationTest.java    # 全命令流端到端集成与异常边界测试（8 用例）
```

## 二、样例工程代码结构分析

### 2.1 原始样例工程类组成与职责

原始仓库基线（提交 `9c68839`）仅包含 `cn.edu.whut.sept.zuul` 单个包下的 **6 个 Java 类**（对应教材第 7.9 节 `zuul-better` 阶段加上独立 `Main` 入口类），尚未引入构建工具和自动化测试。各类的组成与职责如下表所示：

| 类名 | 代码行数 | 核心字段 | 核心方法 | 职责说明 |
| :--- | :---: | :--- | :--- | :--- |
| `Main` | 9 | 无 | `main(String[])` | 程序静态启动入口，实例化 `Game` 并调用 `play()` 启动交互循环。 |
| `Game` | 175 | `parser`、`currentRoom` | `Game()`、`play()`、`createRooms()`、`printWelcome()`、`processCommand(Command)`、`printHelp()`、`goRoom(Command)`、`quit(Command)` | 游戏主控类（实质为上帝类）：创建 5 个校园房间并维护玩家当前位置 `currentRoom`，驱动 REPL 主循环，以 `if-else` 硬编码分派全部命令并直接操作标准输出。 |
| `Room` | 48 | `description`、`exits`（`HashMap<String, Room>`） | `Room(String)`、`setExit(String, Room)`、`getShortDescription()`、`getLongDescription()`、`getExitString()`、`getExit(String)` | 场景位置实体类：封装房间描述与方向出口映射，提供房间长/短描述及相邻房间查询。 |
| `Parser` | 46 | `commands`、`reader`（`Scanner`） | `Parser()`、`getCommand()`、`showCommands()` | 命令行解析器：直接绑定 `System.in` 逐行读取输入，使用临时 `Scanner` 提取前两个单词，经 `CommandWords` 校验首词后构造 `Command` 对象。 |
| `Command` | 33 | `commandWord`、`secondWord` | `Command(String, String)`、`getCommandWord()`、`getSecondWord()`、`isUnknown()`、`hasSecondWord()` | 命令数据对象（DTO）：封装已解析的首词与第二参数词，以 `commandWord == null` 标识无法识别的未知命令。 |
| `CommandWords` | 30 | `validCommands`（`static final String[]`） | `CommandWords()`、`isCommand(String)`、`showAll()` | 命令词汇表：以静态数组维护 `go`、`quit`、`help` 三个合法命令词，提供合法性校验并直接向 `System.out` 打印命令清单。 |

### 2.2 原始地图拓扑与运行时交互流程

原始 `Game.createRooms()` 构建了 5 个校园场景房间，玩家初始位于大学正门外（`outside`）：

```text
[pub] <--west/east--> [outside (起点)] <--east/west--> [theater]
                             |
                        south / north
                             |
                           [lab] <--east/west--> [office]
```

程序运行时的核心交互流程可分为四个阶段：

1. **启动与初始化**：`Main.main()` 创建 `Game` 对象；`Game()` 先调用 `createRooms()` 建立 5 个房间及双向出口并将 `currentRoom` 指向 `outside`，再创建 `Parser`（内部初始化 `CommandWords` 与绑定 `System.in` 的 `Scanner`）。
2. **欢迎信息输出**：`Game.play()` 调用 `printWelcome()` 输出游戏欢迎语及初始房间长描述 `currentRoom.getLongDescription()`。
3. **主命令循环（REPL）**：每次迭代由 `Parser.getCommand()` 打印提示符 `> `、读取整行并切分出最多两个词元，经 `CommandWords.isCommand()` 校验后返回 `Command`；随后 `Game.processCommand()` 通过一连串 `if / else if` 字符串比较分派至 `printHelp()`、`goRoom()` 或 `quit()`。
4. **退出清理**：当 `quit` 命令（不带多余参数）返回 `true` 时退出主循环，输出告别语并结束进程。

原始版本的命令解析与分派交互时序如下图所示：

```mermaid
sequenceDiagram
    participant Main
    participant Game
    participant Parser
    participant CommandWords
    participant Command
    participant Room

    Main->>Game: new Game() & play()
    Game->>Room: getLongDescription()
    loop while !finished
        Game->>Parser: getCommand()
        Parser->>CommandWords: isCommand(word1)
        CommandWords-->>Parser: boolean
        Parser->>Command: new Command(word1/null, word2)
        Parser-->>Game: command
        Game->>Game: processCommand(command)
        alt commandWord == "help"
            Game->>Parser: showCommands()
            Parser->>CommandWords: showAll()
        else commandWord == "go"
            Game->>Room: getExit(direction)
            Room-->>Game: nextRoom
        else commandWord == "quit"
            Game->>Command: hasSecondWord()
        end
    end
```

### 2.3 原始样例工程 UML 类图

依据原始基线源码的字段、方法及依赖关系，绘制原始样例工程 UML 类图如下：

```mermaid
classDiagram
    direction TB

    class Main {
        +main(args : String[]) void$
    }

    class Game {
        -parser : Parser
        -currentRoom : Room
        +Game()
        +play() void
        -createRooms() void
        -printWelcome() void
        -processCommand(command : Command) boolean
        -printHelp() void
        -goRoom(command : Command) void
        -quit(command : Command) boolean
    }

    class Parser {
        -commands : CommandWords
        -reader : Scanner
        +Parser()
        +getCommand() Command
        +showCommands() void
    }

    class CommandWords {
        -validCommands : String[]$
        +CommandWords()
        +isCommand(aString : String) boolean
        +showAll() void
    }

    class Command {
        -commandWord : String
        -secondWord : String
        +Command(firstWord : String, secondWord : String)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }

    class Room {
        -description : String
        -exits : HashMap~String, Room~
        +Room(description : String)
        +setExit(direction : String, neighbor : Room) void
        +getShortDescription() String
        +getLongDescription() String
        -getExitString() String
        +getExit(direction : String) Room
    }

    Main ..> Game : creates & plays
    Game *-- "1" Parser : parser
    Game --> "1" Room : currentRoom
    Game ..> Command : processes
    Parser *-- "1" CommandWords : commands
    Parser ..> Command : creates
    Room --> "*" Room : exits
```

### 2.4 系统性设计缺陷与代码质量诊断

尽管原始样例代码已经采用 `HashMap` 封装了 `Room` 的出口并由 `Room` 自身负责生成描述，但对照 *Objects First with Java* 第 7 章的设计原则、`README.md` 任务要求与现代工程质量标准，共识别出 **14 项明确的设计与规范缺陷**，汇总如下表：

| 编号 | 缺陷类别 | 问题定位 | 缺陷描述与违背原则 | 改进方案与闭环状态 |
| :---: | :--- | :--- | :--- | :--- |
| D1 | 命令分派 `if-else` 膨胀（核心） | `Game.java` (`processCommand`) | 通过 `if / else if (commandWord.equals(...))` 分派命令并将全部逻辑堆砌在 `Game` 中；每新增命令均须修改 `CommandWords` 与 `Game`，违背开闭原则（OCP）、单一职责原则（SRP）与改动局部化要求。 | 引入 `CommandHandler` 接口与 `CommandWords` 注册表（`LinkedHashMap`），`Game.processCommand()` 纯查表分派（已闭环）。 |
| D2 | 隐性耦合（Implicit Coupling） | `CommandWords.java` 与 `Game.java` | 命令字 `"go"`、`"quit"`、`"help"` 同时硬编码在 `CommandWords.validCommands` 数组与 `Game` 的条件分支中，修改或重命名命令时编译器无法捕获遗漏。 | 以 `CommandWords` 作为唯一命令注册中心统一维护“命令词 → 处理器”映射，帮助列表与执行分派自动同步（已闭环）。 |
| D3 | UI 与业务逻辑强耦合 | `CommandWords.showAll()`、`Parser`、`Game` | `CommandWords` 与 `Parser` 直接调用 `System.out.print/println`，且硬编码依赖 `System.in` / `System.out`，违背 UI/逻辑分离（预见性）并阻碍自动化测试。 | `CommandWords` 与 `Parser` 改为返回纯字符串的 `getCommandList()`；`Game` 与 `Parser` 支持注入 `InputStream`、`PrintStream` 与 `Random`（已闭环）。 |
| D4 | 责任驱动缺失：无 `Player` 类 | `Game.java` (`currentRoom`) | 玩家位置由 `Game` 直接持有，扩展路径历史、背包、负重上限等玩家状态时将导致 `Game` 类内聚度急剧恶化。 | 抽离高内聚 `Player` 实体类封装姓名、当前房间、路径历史栈、随身物品列表与负重上限（已闭环）。 |
| D5 | 领域模型与多态扩展点缺失 | `Room.java` | 房间仅含描述与出口，缺乏独立 `Item` 物品模型，也无多态房间进入钩子以支持传送房间扩展。 | 新增不可变 `Item` 类，扩展 `Room` 任意物品管理及 `onEnter(Game)` 钩子，派生 `TransporterRoom`（已闭环）。 |
| D6 | 面向实现编程与非确定性输出 | `Room.java` (`exits`, `getExitString`) | 字段声明为具体类 `HashMap`；`getExitString()` 在循环中使用 `+=` 拼接且遍历顺序不确定；`setExit()` 缺少空值校验。 | 字段改用 `Map<String, Room>` 接口与 `TreeMap` 实现稳定字母序输出，使用 `StringBuilder` 拼接并补全参数校验（已闭环）。 |
| D7 | 资源泄漏隐患 | `Parser.java` (`getCommand`) | 每次调用创建的 `Scanner tokenizer = new Scanner(inputLine)` 从未关闭，触发静态分析告警。 | 使用 `try (Scanner tokenizer = new Scanner(inputLine))` 自动回收资源（已闭环）。 |
| D8 | 输入流 EOF 崩溃风险 | `Parser.java` (`getCommand`) | 调用 `reader.nextLine()` 前未检查 `reader.hasNextLine()`，管道输入结束或终端触发 EOF 时直接抛出 `NoSuchElementException`。 | 前置 `if (!reader.hasNextLine()) return null;`，`Game.play()` 遇 `null` 优雅退出循环（已闭环）。 |
| D9 | 缺乏构建脚本与自动化测试 | 仓库根目录 | 原始仓库无 `pom.xml`、无 `test/` 目录及任何单元测试，无法支撑重构与回归验证。 | 新增 `pom.xml`、4 个 JUnit 5 测试类（21 用例）及 `.github/workflows/ci.yml`（已闭环）。 |
| D10 | `Game.java` 类 Javadoc 位置错误 | `Game.java` 第 1–14 行 | 类级文档注释 `/** ... */` 误写在 `package cn.edu.whut.sept.zuul;` 语句之前，导致 `javadoc` 忽略类说明并触发 linter 告警。 | 将类级 Javadoc 移至 `package` 与 `import` 语句之后、`public class Game` 声明紧上方（已闭环）。 |
| D11 | Javadoc 严重缺失且不完整 | 全部 6 个类及包文档 | 除 `Game` 外其余 5 个类零 Javadoc；缺少 `package-info.java`；`Game.goRoom`、`Game.quit` 缺 `@param` 标记。 | 为双包补充 `package-info.java`，为全部 25 个主源码与测试文件补全规范中文 Javadoc，通过 `-Xdoclint:all` 0 告警（已闭环）。 |
| D12 | 代码格式与风格不统一 | 全部 6 个类 | 混用 K&R 与 Allman 大括号、`if(` 与 `for(` 关键字后缺空格、单行 `if` 缺大括号、行尾存在多余空白、文件末尾缺换行符或有多余空行。 | 统一执行 UTF-8 无 BOM、4 空格缩进、K&R 大括号、无通配符 import、规范留白、无尾随空格与单换行符结尾（已闭环）。 |
| D13 | `.gitignore` 规则不完整 | `.gitignore` | 未忽略 `/target/*`、`/docs/*`、`*.class`，存在误提交编译产物与临时文档风险。 | 补充忽略规则并在每次提交前检查仓库洁净度（已闭环）。 |
| D14 | 缺少根目录实训报告 | 仓库根目录 | 尚未创建 `README.md` 要求的同级 `REPORT.md`。 | 在独立分支 `docs/report` 完成本报告并合并至 `master` 打标 `v2.1-report`（已闭环）。 |

## 三、代码规范标注与静态质量分析

### 3.1 Javadoc 分层标注策略与实践

按照 `README.md` 任务要求第 2 条“基于 javadoc 规范标注代码，对包、类、方法、代码片段、参数和语句等代码层次进行注释”，本项目在第一阶段（分支 `docs/javadoc`，里程碑 `v0.1-annotated`）及后续全部重构扩充迭代中，严格贯彻五级注释体系：

1. **包级文档（`package-info.java`）**：分别为核心包 `src/cn/edu/whut/sept/zuul/package-info.java` 与命令处理器子包 `src/cn/edu/whut/sept/zuul/command/package-info.java` 编写包级说明，明确模块边界、设计模式与依赖关系。
2. **类与接口级文档**：在每个 `public` 类与函数式接口上方编写职责摘要、核心设计意图（使用 `<p>` 分段与 `{@link ...}` / `{@code ...}` 交叉引用）、`@author` 与 `@version` 标签。
3. **字段与常量级文档**：为所有静态常量与实例成员变量（包括 `private` 字段）编写单行 Javadoc，配合 `javadoc -private` 校验确保无遗漏。
4. **构造方法与方法级文档**：完整标注方法功能摘要、全部参数 `@param`、返回值 `@return` 以及防御性校验抛出的异常 `@throws IllegalArgumentException`。
5. **关键代码段行内注释**：在校园地图连接、随机魔法饼干投放、`try-with-resources` 分词、传送室清空历史防循环、背包优先/地面次选消耗逻辑等关键语句处补充简洁清晰的中文单行注释，解释“为何如此设计”而非复述语法。

以下为命令子包 `package-info.java` 的包级 Javadoc 标注示例：

```java
/**
 * 游戏命令模式处理器子包.
 *
 * <p>本包基于命令模式（Command Pattern）定义统一的命令执行接口 {@link cn.edu.whut.sept.zuul.command.CommandHandler}
 * 及其具体命令实现类，通过与命令注册表配合彻底消除主控类中的条件分支分派，满足开闭原则（OCP）。
 *
 * @author World-of-Zuul Contributors
 * @version 1.0
 */
package cn.edu.whut.sept.zuul.command;
```

### 3.2 Game 类注释位置缺陷修正与编码风格统一

在代码审查阶段，发现原始 `Game.java` 存在典型的 Javadoc 语法陷阱（缺陷 D10）：类级文档注释被放置在 `package cn.edu.whut.sept.zuul;` 声明之前。依据 Java 语言规范与 Javadoc 解析规则，位于 `package` 之前的文档注释不会绑定到类声明上，不仅会导致生成的 API 文档缺失 `Game` 类说明，还会触发静态检查报错。重构中将其修正至 `package` 与 `import` 块之后、`public class Game` 紧上方，并在后续所有新增类中严格遵守此顺序。

同时，针对原始代码的格式混乱问题（缺陷 D12）以及仓库内置的 `.github/workflows/linter.yml`（基于 `github/super-linter@v4`），全项目 25 个 `.java` 源码文件与配置文件统一遵循以下编码规范：

- 字符编码与行尾：全部采用 **UTF-8（无 BOM）**，无任何行尾尾随空白，文件末尾严格保留单个换行符。
- 缩进与导入：统一采用 **4 空格缩进**（零 Tab 字符），禁止通配符 `import`（如 `java.util.*`），按项目包与 JDK 标准包分组排序。
- 控制结构与留白：统一采用 K&R 大括号风格，所有 `if`、`else`、`for`、`while` 均强制保留大括号并在关键字与左括号之间保留单个空格。
- 忽略规则与仓库洁净：补充 `.gitignore` 忽略 `/target/*`、`/docs/*` 与 `*.class`，杜绝编译产物污染提交历史。

### 3.3 静态检查与 Javadoc 门禁验证结果

在最终交付版本（`v2.0-release`）上对全部源码、测试代码及配置文件执行了全量编译、严格 Javadoc 校验与静态风格扫描，结果全部通过：

| 检查项 | 覆盖范围 | 执行命令 / 校验标准 | 检查结果 |
| :--- | :--- | :--- | :---: |
| 主源码编译 | `src/` 全部 21 个 `.java` | `javac --release 17 -encoding UTF-8` | PASS（0 errors） |
| 测试源码编译 | `test/` 全部 4 个 `.java` | `javac --release 17 -encoding UTF-8` | PASS（0 errors） |
| 主源码严格 Javadoc 校验 | `src/` 双包（含 `package-info.java`） | `javadoc -encoding UTF-8 -charset UTF-8 -private -Xdoclint:all` | PASS（0 errors, 0 warnings） |
| 全量源码与测试 Javadoc 校验 | `src/` + `test/` 共 25 个 `.java` | `javadoc -encoding UTF-8 -charset UTF-8 -private -Xdoclint:all` | PASS（0 errors, 0 warnings） |
| 静态格式与配置文件扫描 | 25 个 `.java`、`pom.xml`、`ci.yml`、`linter.yml` | UTF-8 无 BOM、4 空格缩进、无 Tab、无通配符 import、无尾随空格、EOF 单换行、XML/YAML 语法合法 | PASS（0 issues） |

## 四、核心架构重构设计与实现

### 4.1 专题剖析：消除 Game.processCommand() 的 if-else 分派（命令模式 + 注册表）

#### 4.1.1 原始设计的架构弊端

`README.md` 任务要求第 3 条特别指出了原始 `Game.processCommand()` 的核心结构缺陷：当用户输入被解析后，该方法依赖一连串 `if / else if (commandWord.equals(...))` 将执行流硬编码分派至 `Game` 内部的私有方法。从面向对象设计原则审视，该方案存在四重严重问题：

1. **违背开闭原则（OCP）**：每当需要新增一条游戏指令（如本次实训扩充的 `look`、`back`、`take`、`drop`、`items`、`eat`），都必须同时打开并修改 `CommandWords.validCommands` 与 `Game.processCommand()`，系统对扩展不是开放的，对修改不是关闭的。
2. **违背单一职责原则（SRP）与引发上帝类膨胀**：`Game` 同时承担地图初始化、主循环调度、玩家位置维护与全部具体命令的业务实现。当命令数量从 3 个扩展到 9 个乃至几十个时，`Game.java` 将急剧膨胀为难以阅读和维护的“上帝类”。
3. **存在隐性耦合（Implicit Coupling）**：命令动词字符串在 `CommandWords` 与 `Game` 两处重复硬编码。如果开发者在 `CommandWords` 中添加或重命名了某个命令字，却遗漏同步修改 `Game.processCommand()`，编译器无法给出任何错误提示，故障会潜伏至运行时。
4. **违背改动局部化与可测试性差**：单个命令的逻辑深埋在 `Game` 的 `private` 方法中，无法针对单条命令编写独立的单元测试，也无法在运行时按需动态挂载自定义扩展命令。

#### 4.1.2 命令模式与命令注册表重构方案

为了彻底解决上述弊端，重构引入了**命令模式（Command Pattern）**与**命令注册表（Command Registry）**相结合的模块化架构：

- **抽象命令执行契约**：在新建的 `cn.edu.whut.sept.zuul.command` 子包中定义函数式接口 `CommandHandler`，统一约定命令执行签名 `boolean execute(Game game, Command command)`（返回 `true` 表示结束游戏循环，返回 `false` 表示继续游戏）。
- **单命令单类的高内聚封装**：将每条具体指令拆分为独立的 `CommandHandler` 实现类（`GoCommand`、`QuitCommand`、`HelpCommand`、`LookCommand`、`BackCommand`、`TakeCommand`、`DropCommand`、`ItemsCommand`、`EatCommand`），每个类仅关注单一指令的参数校验与领域协作。
- **单一数据源的命令注册表**：重构 `CommandWords`，使用有序映射 `Map<String, CommandHandler> commands = new LinkedHashMap<>()` 作为唯一注册中心，集中维护“命令词 → 处理器实例”的绑定关系，并提供 `registerCommand(String, CommandHandler)`、`getHandler(String)`、`isCommand(String)` 与 `getCommandList()` 方法。
- **零分支的多态分派**：`Game.processCommand(Command)` 不再出现任何字符串比对或 `if-else` 分支，而是直接从 `commandWords` 查表获取 `CommandHandler` 并调用 `handler.execute(this, command)`；同时对外暴露 `Game.registerCommand(String, CommandHandler)`，支持无侵入式动态扩展。

#### 4.1.3 核心实现代码展示

函数式接口 `CommandHandler.java` 定义了简洁稳定的扩展契约：

```java
@FunctionalInterface
public interface CommandHandler {
    boolean execute(Game game, Command command);
}
```

命令注册表 `CommandWords.java` 通过 `LinkedHashMap` 统一管理内置命令注册、查询与有序命令列表生成：

```java
public class CommandWords {
    private final Map<String, CommandHandler> commands;

    public CommandWords(boolean registerDefaults) {
        this.commands = new LinkedHashMap<>();
        if (registerDefaults) {
            registerDefaultCommands();
        }
    }

    private void registerDefaultCommands() {
        registerCommand("go", new GoCommand());
        registerCommand("quit", new QuitCommand());
        registerCommand("help", new HelpCommand());
        registerCommand("look", new LookCommand());
        registerCommand("back", new BackCommand());
        registerCommand("take", new TakeCommand());
        registerCommand("drop", new DropCommand());
        registerCommand("items", new ItemsCommand());
        registerCommand("eat", new EatCommand());
    }

    public void registerCommand(String commandWord, CommandHandler handler) {
        if (commandWord == null || commandWord.isBlank()) {
            throw new IllegalArgumentException("Command word must not be null or blank.");
        }
        if (handler == null) {
            throw new IllegalArgumentException("Command handler must not be null.");
        }
        commands.put(commandWord, handler);
    }

    public String getCommandList() {
        return String.join(" ", commands.keySet());
    }
}
```

重构后的 `Game.processCommand(Command)` 精简至 12 行，彻底消除了命令分派条件链：

```java
public boolean processCommand(Command command) {
    if (command == null || command.isUnknown()) {
        output.println("I don't know what you mean...");
        return false;
    }

    CommandHandler handler = commandWords.getHandler(command.getCommandWord());
    if (handler == null) {
        output.println("I don't know what you mean...");
        return false;
    }
    return handler.execute(this, command);
}
```

#### 4.1.4 扩展性与开闭原则（OCP）验证

在该架构下，后续新增 6 条业务命令（`look`、`back`、`take`、`drop`、`items`、`eat`）时，均未对 `Game.processCommand()` 或 `Parser` 做过一行修改。此外，单元测试 `CommandAndParserTest.dynamicCommandRegistrationSatisfiesOcp()` 在运行时通过 `game.registerCommand("ping", ...)` 直接以 Lambda 表达式注册了一条自定义命令，验证了以下特性：

- `Parser` 立即自动识别新命令词 `ping`；
- `Game.processCommand()` 无需修改即可准确分派执行新命令；
- `help` 命令输出的可用命令列表自动包含 `ping`，彻底消除了原架构中的隐性耦合。

### 4.2 其余关键结构重构与缺陷修复

除命令模式核心重构外，项目同步落地了四项关键底层重构：

- **责任驱动抽离 `Player` 实体**：将原先挂在 `Game` 中的 `currentRoom` 迁入独立实体 `Player`，并顺理成章地将玩家姓名、访问路径历史栈、背包集合与负重上限全部内聚在 `Player` 中，使 `Game` 回归流程编排与上下文协调本职。
- **UI/IO 解耦与依赖注入（DI）**：
  - 将 `CommandWords.showAll()` 与 `Parser.showCommands()` 重构为返回纯文本的 `getCommandList()`，仅由展示层（`HelpCommand`）负责输出，为未来迁移至 GUI 或网络版扫清障碍；
  - 为 `Game` 新增 `Game(InputStream input, PrintStream output, Random random)` 构造器，为 `Parser` 新增 `Parser(CommandWords commands, InputStream input, PrintStream output)` 构造器，保留默认无参构造以兼容直接运行 `Main`，同时实现无需劫持全局标准流的确定性端到端自动化测试。
- **`Parser` 资源安全与 EOF 防护**：
  - 使用 `try (Scanner tokenizer = new Scanner(inputLine))` 自动关闭临时分词扫描器，修复缺陷 D7；
  - 显式使用 `StandardCharsets.UTF_8` 初始化 `Scanner`，并在 `reader.nextLine()` 前增加 `if (!reader.hasNextLine()) { return null; }` 判断，配合 `Game.play()` 遇到 `null` 时安全跳出循环，彻底消除 EOF 崩溃风险（缺陷 D8）。
- **`Room` 面向接口与确定性输出优化**：
  - 将出口容器声明为接口 `Map<String, Room>` 并以 `TreeMap` 实例化，确保 `getExitString()` 始终按方向字母顺序（如 `Exits: east south west`）稳定输出；
  - 使用 `StringBuilder` 替代循环中的字符串 `+=` 拼接，并为 `Room` 构造方法、`setExit`、`addItem` 及 `onEnter` 补全空值/空白参数防御性校验（统一抛出 `IllegalArgumentException`）。

### 4.3 重构及扩充后的完整 UML 类图

重构与五项功能扩充全部完成后，系统划分为核心包 `core_pkg`（`cn.edu.whut.sept.zuul`）与命令子包 `command_pkg`（`cn.edu.whut.sept.zuul.command`），完整类结构及依赖关系如下图所示：

```mermaid
classDiagram
    direction TB

    namespace core_pkg {
        class Main {
            -Main()
            +main(args : String[]) void$
        }

        class Game {
            -commandWords : CommandWords
            -parser : Parser
            -output : PrintStream
            -random : Random
            -rooms : List~Room~
            -cookieRoom : Room
            -transporterRoom : TransporterRoom
            -player : Player
            +Game()
            +Game(input : InputStream, output : PrintStream, random : Random)
            +play() void
            +processCommand(command : Command) boolean
            +registerCommand(commandWord : String, handler : CommandHandler) void
            +enterRoom(nextRoom : Room) void
            +getPlayer() Player
            +getParser() Parser
            +getCommandWords() CommandWords
            +getRooms() List~Room~
            +getOutput() PrintStream
        }

        class Player {
            +DEFAULT_NAME : String$
            +DEFAULT_MAX_WEIGHT : int$
            -name : String
            -currentRoom : Room
            -roomHistory : Deque~Room~
            -carriedItems : List~Item~
            -maxWeight : int
            +moveTo(nextRoom : Room) void
            +goBack() Room
            +canGoBack() boolean
            +clearHistory() void
            +takeItem(itemName : String) Item
            +dropItem(itemName : String) Item
            +dropAllItems() List~Item~
            +removeCarriedItem(itemName : String) Item
            +getCurrentWeight() int
            +getMaxWeight() int
            +increaseMaxWeight(delta : int) void
            +getCarriedItemsDescription() String
        }

        class Room {
            -description : String
            -exits : Map~String, Room~
            -items : List~Item~
            +setExit(direction : String, neighbor : Room) void
            +getExit(direction : String) Room
            +getExitString() String
            +addItem(item : Item) void
            +removeItem(itemName : String) Item
            +getItem(itemName : String) Item
            +getTotalItemWeight() int
            +getItemsDescription() String
            +getLongDescription() String
            +onEnter(game : Game) Room
        }

        class TransporterRoom {
            -destinations : List~Room~
            -random : Random
            +selectRandomDestination() Room
            +getDestinations() List~Room~
            +onEnter(game : Game) Room
        }

        class Item {
            -name : String
            -description : String
            -weight : int
            -canBePickedUp : boolean
            +getName() String
            +getDescription() String
            +getWeight() int
            +canBePickedUp() boolean
        }

        class Parser {
            -commands : CommandWords
            -reader : Scanner
            -output : PrintStream
            +getCommand() Command
            +getCommandList() String
        }

        class Command {
            -commandWord : String
            -secondWord : String
            +getCommandWord() String
            +getSecondWord() String
            +isUnknown() boolean
            +hasSecondWord() boolean
        }

        class CommandWords {
            -commands : Map~String, CommandHandler~
            +registerCommand(commandWord : String, handler : CommandHandler) void
            +getHandler(commandWord : String) CommandHandler
            +isCommand(aString : String) boolean
            +getCommandList() String
        }
    }

    namespace command_pkg {
        class CommandHandler {
            <<interface>>
            +execute(game : Game, command : Command) boolean
        }
        class GoCommand {
            +execute(game : Game, command : Command) boolean
        }
        class HelpCommand {
            +execute(game : Game, command : Command) boolean
        }
        class QuitCommand {
            +execute(game : Game, command : Command) boolean
        }
        class LookCommand {
            +execute(game : Game, command : Command) boolean
        }
        class BackCommand {
            +execute(game : Game, command : Command) boolean
        }
        class TakeCommand {
            +execute(game : Game, command : Command) boolean
        }
        class DropCommand {
            +execute(game : Game, command : Command) boolean
        }
        class ItemsCommand {
            +execute(game : Game, command : Command) boolean
        }
        class EatCommand {
            +MAGIC_COOKIE_NAME : String$
            +COOKIE_CAPACITY_BONUS : int$
            +execute(game : Game, command : Command) boolean
        }
    }

    Main ..> Game : creates & plays
    Game *-- "1" CommandWords : commandWords
    Game *-- "1" Parser : parser
    Game *-- "1" Player : player
    Game o-- "*" Room : rooms
    Game --> "1" TransporterRoom : transporterRoom
    Game ..> CommandHandler : dispatches
    Parser --> "1" CommandWords : commands
    Parser ..> Command : creates
    CommandWords o-- "*" CommandHandler : commands
    Player --> "1" Room : currentRoom
    Player o-- "*" Room : roomHistory
    Player o-- "*" Item : carriedItems
    Room --> "*" Room : exits
    Room o-- "*" Item : items
    Room <|-- TransporterRoom
    TransporterRoom --> "1..*" Room : destinations

    CommandHandler <|.. GoCommand
    CommandHandler <|.. HelpCommand
    CommandHandler <|.. QuitCommand
    CommandHandler <|.. LookCommand
    CommandHandler <|.. BackCommand
    CommandHandler <|.. TakeCommand
    CommandHandler <|.. DropCommand
    CommandHandler <|.. ItemsCommand
    CommandHandler <|.. EatCommand
```

### 4.4 重构前后架构指标对比

| 评估维度 | 原始样例工程（`9c68839`） | 重构扩充后工程（`v2.0-release`） |
| :--- | :--- | :--- |
| 包与类型规模 | 1 个包、6 个类 | 2 个包、18 个类 + 1 个函数式接口 + 2 个 `package-info.java` |
| 命令分派机制 | `Game.processCommand()` 内硬编码 `if-else` 链 | `CommandHandler` 命令模式 + `CommandWords` 注册表查表分派 |
| 新增命令修改成本 | 须修改 `CommandWords` 数组与 `Game` 方法，存在隐性耦合 | 新增一个 `CommandHandler` 实现并在注册表注册，零修改调度逻辑 |
| UI 与业务解耦 | `CommandWords`、`Parser`、`Game` 直接硬编码 `System.in/out` | `getCommandList()` 返回纯字符串；`Game`/`Parser` 支持 DI 注入流与 `Random` |
| 玩家与物品建模 | 无 `Player` 与 `Item` 类，位置散落在 `Game` 中 | 高内聚 `Player`（路径栈+背包负重）与不可变值对象 `Item` |
| 房间扩展与输出稳定性 | `HashMap` 无序遍历 + 循环 `+=` 拼接，无多态扩展点 | `TreeMap` 字母序 + `StringBuilder` + `onEnter(Game)` 多态钩子 |
| 健壮性与资源管理 | 临时 `Scanner` 泄漏、EOF 抛出 `NoSuchElementException` | `try-with-resources` 防泄漏、EOF 优雅退出、全接口 `IllegalArgumentException` 校验 |
| 文档与自动化测试 | 5/6 类无 Javadoc、`Game` 注释位置错误、0 单元测试 | 全量 Javadoc `-Xdoclint:all` 0 告警、21 个 JUnit 5 用例 100% 通过 + Maven CI |

## 五、功能扩充设计与实现说明

在重构后的可扩展架构之上，项目完整实现了 `README.md` 功能扩充参考列表中的**全部前 5 项需求**，并对校园地图与主题物件进行了丰富设计。扩充后的地图拓扑结构如下：

```text
[pub: mug(2), snack(1)] <--west/east--> [outside(起点): map(1), statue(50, immovable)] <--east/west--> [theater: script(2), projector(30, immovable)]
                                                              |
                                                         south / north
                                                              |
                                        [lab: laptop(6), server(100, immovable)] <--east/west--> [office: key(1), textbook(5)]
                                                              |
                                                            south
                                                              v
                                        [transporterRoom (随机传送至以上 5 间普通房间之一)]
                                    （注：此外还会通过可注入 Random 在 5 间普通房间之一随机投放 1 块 magic cookie）
```

### 5.1 扩充一：物品系统与 look 命令

- **不可变物品模型 `Item`**：封装 `name`（命令交互名）、`description`（详细说明）、`weight`（非负整数重量）和 `canBePickedUp`（是否可拾取标记，区分便携物品与 `statue`、`projector`、`server` 等不可移动场景重物）。重写 `toString()`、`equals()` 与 `hashCode()`，确保在房间与玩家背包之间传递时的值语义安全。
- **房间任意数量物品管理**：在 `Room` 中维护 `List<Item> items`，提供 `addItem(Item)`、忽略大小写的 `getItem(String)` 与 `removeItem(String)`、不可变视图 `getItems()`、`getTotalItemWeight()` 总重统计以及 `getItemsDescription()` 格式化输出。即便房间内无物品，仍一致返回 `"Items (total weight: 0): none"`，并在 `Room.getLongDescription()` 中自动拼接位置、出口与室内全部物品。
- **`LookCommand` 实现**：不带参数输入 `look` 时打印当前房间的完整描述（含所有物品与总重）；附带物品名输入 `look <item>` 时针对性展示该物件的详细信息，物品不存在时给出友好提示。

### 5.2 扩充二与三：单步与多级 back 命令

- **基于 `Deque<Room>` 的路径历史栈**：在 `Player` 中维护 `Deque<Room> roomHistory = new ArrayDeque<>()`。常规移动调用 `moveTo(Room)` 时先将当前房间压栈再更新位置；调用 `goBack()` 时从栈顶弹出最近离开的房间并恢复当前位置；连续调用 `back` 可逐层回溯任意步数直至游戏起点。
- **边界与异常防护**：`BackCommand` 在接收到多余参数（例如 `back north`）时拦截并提示 `"Back where? Just type 'back' without extra arguments."`；当路径栈为空（位于起点或刚完成传送）时，通过 `player.canGoBack()` 检测并输出 `"You cannot go back any further; there is no previous room in history."`，不会抛出 `NoSuchElementException`。

### 5.3 扩充四：独立 Player 背包负重、物品命令与魔法饼干机制

- **玩家背包与负重控制**：`Player` 维护 `name`（默认 `"Adventurer"`）、`carriedItems` 列表与 `maxWeight`（默认上限 `10`），提供 `getCurrentWeight()`、`getRemainingCapacity()`、`canCarry(Item)`、`takeItem(String)`、`dropItem(String)`、`dropAllItems()`、`removeCarriedItem(String)` 与 `increaseMaxWeight(int)` 方法。
- **`TakeCommand` 四重校验**：执行 `take <item>` 时按顺序检查参数是否缺失、当前房间是否存在该物品、物品是否允许拾取（如不可移动的 `statue`）以及拾取后总重量是否超过 `maxWeight`。超重时输出包含物品重量、当前负重与上限的明确提示，例如 `Too heavy! Cannot pick up 'textbook' (weight: 5). Current load: 10/10.`。
- **`DropCommand` 单件与全部丢弃**：支持 `drop <item>` 将单件随身物品放回当前房间，也支持 `drop all`（常量 `DROP_ALL_KEYWORD = "all"`）一次性将背包内全部物品放回当前房间；对缺参、未持有该物品及空背包执行 `drop all` 均提供清晰反馈。
- **`ItemsCommand` 双向清点**：拒绝多余参数；正常执行时同时输出当前房间名称、当前房间全部物品及总重量（`Room.getItemsDescription()`），以及玩家随身携带的全部物品、当前总重量与负重上限（`Player.getCarriedItemsDescription()`）。
- **魔法饼干随机投放与 `EatCommand` 双路径食用**：
  - `Game.placeMagicCookie()` 借助注入的 `Random` 在 5 间普通房间中随机选取一间放置 `cookie`（重量 `1`，可拾取）；
  - `EatCommand` 校验输入目标为 `cookie` 后，优先调用 `player.removeCarriedItem("cookie")` 从背包消耗，若背包未携带则自动检查 `currentRoom.removeItem("cookie")` 直接从当前房间地面食用——这一双路径设计巧妙避免了“玩家已满载（`10/10`）看到地上饼干却拾不起来吃”的死锁体验；食用成功后调用 `player.increaseMaxWeight(10)` 将负重上限提升 `10` 点。

### 5.4 扩充五：随机传送房间 TransporterRoom 与多态钩子

为在不破坏 `GoCommand` 与 `Game` 封装的前提下接入特殊房间行为，在父类 `Room` 中设计了领域生命周期钩子方法 `onEnter(Game)`：普通房间默认调用 `game.getPlayer().moveTo(this)` 并返回 `this`；子类 `TransporterRoom extends Room` 重写该钩子实现随机传送逻辑，`Game.enterRoom(Room)` 仅通过多态调用即可统一处理所有房间类型，无需任何 `instanceof` 分支判断。

- **安全目标筛选**：`TransporterRoom` 构造器自动过滤 `null`、自身引用以及其他 `TransporterRoom` 实例，确保候选落点至少包含 1 个有效普通房间，杜绝自传送或链式死循环。
- **确定性可测随机源**：支持注入 `Random` 实例，线上使用真随机，测试中注入固定种子即可稳定复现传送落点。
- **防 `back` 循环机制**：玩家踏入传送室并被随机传送至目标房间时，调用 `game.getPlayer().clearHistory()` 清空此前访问历史栈，并使用 `setCurrentRoom(destination)` 直接设置落点（不把传送室压栈），彻底防止玩家在传送后输入 `back` 再次掉回传送室形成无限循环。

核心多态钩子与传送实现代码如下：

```java
// Room.java — 普通房间默认进入行为
public Room onEnter(Game game) {
    if (game == null) {
        throw new IllegalArgumentException("Game must not be null.");
    }
    game.getPlayer().moveTo(this);
    return this;
}

// TransporterRoom.java — 传送室多态重写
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
```

### 5.5 端到端交互运行实录

以下为直接执行 `java cn.edu.whut.sept.zuul.Main` 的真实端到端交互日志，完整串联了 `help`、`look`、`look map`、尝试拾取不可移动物品 `statue`、`take`、`items`、满载后超重拦截 `textbook`、多级 `back` 回退、进入 `lab` 南侧传送室并验证传送后历史清空、`drop all` 全部丢弃以及 `quit` 退出流程：

```text
Welcome to the World of Zuul!
World of Zuul is a new, incredibly boring adventure game.
Type 'help' if you need help.

You are outside the main entrance of the university.
Exits: east south west
Items (total weight: 51):
  - map (a folded campus map, weight: 1)
  - statue (a heavy bronze university founder statue, weight: 50, immovable)
> You are lost. You are alone. You wander
around at the university.

Your command words are:
go quit help look back take drop items eat
> You are outside the main entrance of the university.
Exits: east south west
Items (total weight: 51):
  - map (a folded campus map, weight: 1)
  - statue (a heavy bronze university founder statue, weight: 50, immovable)
> You inspect: map (a folded campus map, weight: 1)
> You cannot pick up 'statue'; it is immovable.
> You picked up: map (a folded campus map, weight: 1). Current load: 1/10.
> You are in the campus pub.
Exits: east
Items (total weight: 3):
  - mug (a ceramic campus pub mug, weight: 2)
  - snack (a bag of salted pretzels, weight: 1)
> You picked up: mug (a ceramic campus pub mug, weight: 2). Current load: 3/10.
> You picked up: snack (a bag of salted pretzels, weight: 1). Current load: 4/10.
> Room: in the campus pub
Items (total weight: 0): none
Carried items (total weight: 4/10):
  - map (a folded campus map, weight: 1)
  - mug (a ceramic campus pub mug, weight: 2)
  - snack (a bag of salted pretzels, weight: 1)
> You are outside the main entrance of the university.
Exits: east south west
Items (total weight: 50):
  - statue (a heavy bronze university founder statue, weight: 50, immovable)
> You are in a computing lab.
Exits: east north south
Items (total weight: 107):
  - laptop (a heavy workstation laptop, weight: 6)
  - server (a bolted-down rack server cabinet, weight: 100, immovable)
  - cookie (a glowing magic cookie that boosts carrying capacity, weight: 1)
> You picked up: laptop (a heavy workstation laptop, weight: 6). Current load: 10/10.
> You are in the computing admin office.
Exits: west
Items (total weight: 6):
  - key (a silver master office key, weight: 1)
  - textbook (a thick software engineering textbook, weight: 5)
> Too heavy! Cannot pick up 'textbook' (weight: 5). Current load: 10/10.
> You return to the previous room.
You are in a computing lab.
Exits: east north south
Items (total weight: 101):
  - server (a bolted-down rack server cabinet, weight: 100, immovable)
  - cookie (a glowing magic cookie that boosts carrying capacity, weight: 1)
> You return to the previous room.
You are outside the main entrance of the university.
Exits: east south west
Items (total weight: 50):
  - statue (a heavy bronze university founder statue, weight: 50, immovable)
> You are in a computing lab.
Exits: east north south
Items (total weight: 101):
  - server (a bolted-down rack server cabinet, weight: 100, immovable)
  - cookie (a glowing magic cookie that boosts carrying capacity, weight: 1)
> You arrived in a mysterious teleportation chamber! A swirling energy vortex teleports you to a random location.
Your previous travel history has been cleared by the teleportation.
You are in the campus pub.
Exits: east
Items (total weight: 0): none
> You cannot go back any further; there is no previous room in history.
> You dropped all 4 item(s) into the room. Current load: 0/10.
> Room: in the campus pub
Items (total weight: 10):
  - map (a folded campus map, weight: 1)
  - mug (a ceramic campus pub mug, weight: 2)
  - snack (a bag of salted pretzels, weight: 1)
  - laptop (a heavy workstation laptop, weight: 6)
Carried items (total weight: 0/10): none
> Thank you for playing.  Good bye.
```

## 六、单元测试设计与迭代质量验证

### 6.1 JUnit 5 测试套件架构与用例明细

依据 `README.md` 任务要求第 5 条，在 `test/cn/edu/whut/sept/zuul/` 下构建了覆盖单元测试与端到端集成测试的 **4 个 JUnit 5 测试类、共 21 个测试用例**，同时覆盖正向业务路径、反向错误输入与极端边界条件：

| 序号 | 测试类 | 测试方法名 | 验证目标与正/反向场景覆盖 | 结果 |
| :---: | :--- | :--- | :--- | :---: |
| 1 | `CommandAndParserTest` | `commandStateAndGetters` | `Command` 已知/未知状态判断、首词与第二参数访问器 | PASS |
| 2 | `CommandAndParserTest` | `commandWordsDefaultsAndOrder` | 默认 9 条内置命令按注册顺序返回、不可变命令集合视图 | PASS |
| 3 | `CommandAndParserTest` | `commandWordsEmptyAndValidation` | 空注册表构造、自定义注册与空白/`null` 非法参数拦截 | PASS |
| 4 | `CommandAndParserTest` | `dynamicCommandRegistrationSatisfiesOcp` | 动态注册自定义 `CommandHandler` 验证命令模式与开闭原则（OCP） | PASS |
| 5 | `CommandAndParserTest` | `parserHandlesVariousInputsAndEof` | 单/双/多词输入、空行、未知词识别及输入流 EOF 安全返回 `null` | PASS |
| 6 | `CommandAndParserTest` | `parserRejectsNullDependencies` | `Parser` 构造器传入 `null` 依赖时抛出 `IllegalArgumentException` | PASS |
| 7 | `RoomAndItemTest` | `itemModelAndValidation` | `Item` 不可变属性、零重量边界、`toString`/`equals`/`hashCode` 及非法参数拦截 | PASS |
| 8 | `RoomAndItemTest` | `roomExitsOrderingAndValidation` | `Room` 出口字母序稳定输出、不可变出口视图与非法方向/邻居拦截 | PASS |
| 9 | `RoomAndItemTest` | `roomItemsManagementAndTotalWeight` | 任意数量物品增删、大小写不敏感查询、总重统计及空房间 `total weight: 0` 输出 | PASS |
| 10 | `RoomAndItemTest` | `transporterRoomDeterministicRandomAndPolymorphicEnter` | 过滤无效目标、固定种子确定性传送、多目标随机分布及多态 `onEnter` 清空历史栈 | PASS |
| 11 | `PlayerTest` | `playerConstructorsAndValidation` | 多重载构造器默认值与空白姓名/`null` 房间/非正负重上限拦截 | PASS |
| 12 | `PlayerTest` | `movementAndMultiStepBacktracking` | 多步移动、逐层 `back` 回退至起点、起点边界返回 `null` 与 `clearHistory` | PASS |
| 13 | `PlayerTest` | `inventoryWeightLimitAndDropAll` | 拾取、不可拾取拦截、恰好满载与超重拦截、负重增长、`drop`/`drop all`/`removeCarriedItem` | PASS |
| 14 | `GameCommandsIntegrationTest` | `helpLookGoBackAndErrorPaths` | 端到端验证 `help`、`look`、`go`、多级 `back` 及全部错误参数提示 | PASS |
| 15 | `GameCommandsIntegrationTest` | `takeDropItemsAndWeightLimits` | 端到端验证 `take`、`drop`、`drop all`、`items` 及超重/不可拾取/空房间场景 | PASS |
| 16 | `GameCommandsIntegrationTest` | `eatCookieFromRoomFloorIncreasesCapacity` | 端到端验证满载状态下直接食用地面魔法饼干提升负重上限并成功拾取重物 | PASS |
| 17 | `GameCommandsIntegrationTest` | `eatCookieFromInventoryConsumesWeightAndBoostsMax` | 端到端验证拾取并随身携带魔法饼干后从背包消耗并释放重量与提升上限 | PASS |
| 18 | `GameCommandsIntegrationTest` | `transporterRoomEndToEndAndHistoryReset` | 端到端验证进入传送室自动传送、历史清空后 `back` 提示及传送后正常移动回退 | PASS |
| 19 | `GameCommandsIntegrationTest` | `gamePlayExitsGracefullyOnEof` | 端到端验证输入流提前遇到 EOF 时 `Game.play()` 优雅退出且无异常 | PASS |
| 20 | `GameCommandsIntegrationTest` | `processCommandHandlesNullAndUnregisteredCommand` | `Game.processCommand()` 对 `null` 及未注册命令安全输出错误提示 | PASS |
| 21 | `GameCommandsIntegrationTest` | `gameRejectsNullParameters` | `Game` 依赖注入构造器与 `enterRoom(null)` 统一抛出 `IllegalArgumentException` | PASS |

### 6.2 缺陷暴露与迭代回归闭环

单元测试套件在实践中发挥了真实的质量防线作用，完整经历了“**第 1 轮暴露真实缺陷 → 独立修复分支修复 → 第 2 轮全量回归通过**”的软件工程迭代闭环：

- **第 1 轮全量测试（基线 `master` @ `3d16f73`）**：运行 21 个用例，结果为 **18 通过、3 失败**（耗时 `224 ms`），精准暴露出 2 处容易被人工走查忽略的边界与契约缺陷：
  - **缺陷 1（参数校验契约不一致）**：`Game.enterRoom(Room nextRoom)` 缺少 `null` 校验，传入 `null` 时抛出 `NullPointerException`，违背全项目公开 API 统一抛出 `IllegalArgumentException` 的防御式契约（触发 `GameCommandsIntegrationTest.gameRejectsNullParameters` 失败）。
  - **缺陷 2（空房间物品总重信息缺失）**：`Room.getItemsDescription()` 在房间物品清空后返回 `"Items: none"`，未按 `README.md` 要求始终打印总重量 `0`，与 `Player.getCarriedItemsDescription()` 返回 `"Carried items (total weight: 0/10): none"` 不对称（触发 `RoomAndItemTest.roomItemsManagementAndTotalWeight` 与 `GameCommandsIntegrationTest.takeDropItemsAndWeightLimits` 失败）。
- **定向缺陷修复（分支 `fix/validation-and-item-summary`，提交 `1e414f8`，合并提交 `5f07292`）**：在 `Game.enterRoom()` 补充 `null` 参数判断与 `@throws IllegalArgumentException` Javadoc；将空房间 `Room.getItemsDescription()` 统一调整为 `"Items (total weight: 0): none"`。
- **第 2 轮全量回归验证（`master` @ `bae5adb` / `v2.0-release`）**：将 `test/unit-tests` 变基至最新 `master` 后执行全量测试，**21 / 21 全部通过（0 failures, 0 errors, 0 skipped）**，耗时 `154 ms`。

最终 JUnit 5 全量测试执行汇总日志如下：

```text
Test run finished after 154 ms
[         5 containers found      ]
[         0 containers skipped    ]
[         5 containers started    ]
[         0 containers aborted    ]
[         5 containers successful ]
[         0 containers failed     ]
[        21 tests found           ]
[        21 tests started         ]
[         0 tests skipped         ]
[         0 tests aborted         ]
[        21 tests successful      ]
[         0 tests failed          ]
```

### 6.3 Maven 构建与 GitHub Actions 持续集成配置

为兼顾原始仓库的 `src/` 布局与标准自动化构建生态，项目在根目录配置了 `pom.xml`，将 `<sourceDirectory>` 与 `<testSourceDirectory>` 显式映射至 `src` 和 `test`，集成 Java 17 编译器插件、Surefire 测试运行插件与 UTF-8 Javadoc 生成插件。

同时，在保留原有 `.github/workflows/linter.yml`（`github/super-linter@v4`）的基础上，新增 `.github/workflows/ci.yml` 持续集成工作流，在每次向 `master` 推送或发起 Pull Request 时自动执行 JDK 17 环境准备、`mvn --batch-mode test` 单元测试与 `mvn --batch-mode javadoc:javadoc` 文档构建验证，形成完整的质量门禁闭环。

## 七、个人软件过程（PSP）与 Git 版本管理总结

### 7.1 GitHub Flow 分支策略与 Conventional Commits 规范

整个实训过程严格执行基于主干的 **GitHub Flow** 个人开发工作流，避免直接在 `master` 上零散堆叠提交：

- **主题分支隔离**：按任务阶段依次创建语义化主题分支——`docs/javadoc`、`refactor/command-pattern`、`feat/items-and-look`、`feat/back-command`、`feat/player-inventory-cookie`、`feat/transporter-room`、`fix/validation-and-item-summary`、`test/unit-tests` 与 `docs/report`。
- **原子化 Conventional Commits**：每条提交均遵循 `<type>: <description>` 规范（使用 `docs:`、`chore:`、`build:`、`refactor:`、`feat:`、`fix:`、`test:` 前缀），做到单次提交职责单一、可独立回滚与审查。
- **拓扑保留合并与语义化里程碑**：所有分支均以 `git merge --no-ff` 合并回 `master`，清晰保留每个功能与重构阶段的分叉合并节点，并在关键节点打上带说明的 Annotated Tag（`v0.1-annotated`、`v1.0-refactored`、`v2.0-release` 与 `v2.1-report`）。

### 7.2 真实 Git 提交演进图谱与里程碑

各阶段里程碑与分支交付汇总如下表：

| 里程碑 Tag | 合并提交 / 分支 | 核心交付内容 |
| :--- | :--- | :--- |
| 基线 | `9c68839` (`origin/master`) | 原始 6 类样例工程模板 |
| `v0.1-annotated` | `1013504` (`docs/javadoc`) | 更新 `.gitignore`，补充包级 `package-info.java` 与全量规范中文 Javadoc，修正 `Game.java` 类注释位置 |
| `v1.0-refactored` | `ae6118d` (`refactor/command-pattern`) | 新增 `pom.xml`；引入命令模式与 `CommandWords` 注册表消除 `if-else`；抽离 `Player`；修复 `Parser` 泄漏与 EOF；排序 `Room` 出口与 `Game` DI |
| 特性演进 1 | `435ac4d` (`feat/items-and-look`) | 新增 `Item` 模型、`Room` 任意数量物品管理与 `LookCommand` |
| 特性演进 2 | `1415ce0` (`feat/back-command`) | 在 `Player` 引入 `Deque<Room>` 路径历史栈并实现多级 `BackCommand` |
| 特性演进 3 | `df6051e` (`feat/player-inventory-cookie`) | 实现玩家背包与负重控制、`take`/`drop`/`drop all`/`items`/`eat cookie` 与随机魔法饼干投放 |
| 特性演进 4 | `3d16f73` (`feat/transporter-room`) | 在 `Room` 引入 `onEnter(Game)` 多态钩子，实现 `TransporterRoom` 与防循环历史重置 |
| 质量回归修复 | `5f07292` (`fix/validation-and-item-summary`) | 修复第 1 轮测试暴露的 `Game.enterRoom(null)` 校验缺失与空房间 `total weight: 0` 输出缺陷 |
| `v2.0-release` | `bae5adb` (`test/unit-tests`) | 交付 4 类 21 用例 JUnit 5 测试套件（100% 通过）与 `.github/workflows/ci.yml` |
| `v2.1-report` | `docs/report` → `master` | 完成项目根目录完整实训报告 `REPORT.md` 并以 `--no-ff` 合并封板 |

截至 `v2.0-release` 的真实 `git log --graph --decorate --oneline --all` 提交图谱如下（本报告通过 `docs/report` 分支以 `--no-ff` 合并回 `master` 并打标 `v2.1-report`）：

```text
*   bae5adb (HEAD -> docs/report, tag: v2.0-release, origin/master, origin/HEAD, master) Merge branch 'test/unit-tests': JUnit 5 test suite and Maven CI workflow
|\
| * 60b0770 (origin/test/unit-tests, test/unit-tests) test: add JUnit 5 unit and integration test suite with Maven CI workflow
|/
*   5f07292 Merge branch 'fix/validation-and-item-summary': null guard and empty room weight summary
|\
| * 1e414f8 (origin/fix/validation-and-item-summary, fix/validation-and-item-summary) fix: validate null room in Game.enterRoom and include zero total weight in empty Room.getItemsDescription
|/
*   3d16f73 Merge branch 'feat/transporter-room': polymorphic transporter room
|\
| * c95ff6c (origin/feat/transporter-room, feat/transporter-room) feat: integrate TransporterRoom into campus map and refine back boundary message
| * b768f41 feat: add polymorphic onEnter hook in Room and implement TransporterRoom
|/
*   df6051e Merge branch 'feat/player-inventory-cookie': player inventory and magic cookie
|\
| * 43bf75c (origin/feat/player-inventory-cookie, feat/player-inventory-cookie) feat: add take, drop, items, and eat commands with magic cookie placement
| * 4e44f2e feat: add inventory and weight capacity management to Player
|/
*   1415ce0 Merge branch 'feat/back-command': multi-step back command
|\
| * 1c9eb87 (origin/feat/back-command, feat/back-command) feat: add and register BackCommand with boundary validation
| * bce7751 feat: track room history stack in Player for multi-step backtracking
|/
*   435ac4d Merge branch 'feat/items-and-look': room items and look command
|\
| * 57d8efd (origin/feat/items-and-look, feat/items-and-look) feat: add LookCommand and populate themed items across rooms
| * ebc2d02 feat: add Item model and support arbitrary items in Room
|/
*   ae6118d (tag: v1.0-refactored) Merge branch 'refactor/command-pattern': command pattern and core refactoring
|\
| * cb68cce (origin/refactor/command-pattern, refactor/command-pattern) refactor: extract Player, fix Parser resource leak, sort Room exits, and support Game DI
| * 925060f refactor: introduce Command Pattern and CommandWords registry
| * 087ca5c build: add Maven pom.xml with Java 17 and JUnit 5 configuration
|/
*   1013504 (tag: v0.1-annotated) Merge pull request #1 from Yjcw/docs/javadoc
|\
| * cdc56cf (origin/docs/javadoc, docs/javadoc) docs: add package-info and complete Chinese Javadoc for core classes
| * 6402e7c chore: update .gitignore for target, docs, and class files
|/
* 9c68839 Update README.md
* 4fe9a7e Update Parser.java
* 477f3c3 init repostory
```

### 7.3 实训总结与工程反思

通过本次对 “World of Zuul” 样例工程的深度剖析、规范标注、架构重构、功能扩充与测试验证，在软件工程实践上获得了四点核心体会：

1. **先重构、再扩充的工程回报极高**：若直接在原始 `Game.processCommand()` 的 `if-else` 结构上叠加 6 条新命令与背包/传送逻辑，代码会迅速失控。先行建立 `CommandHandler` + `CommandWords` 注册表并抽离 `Player` 后，后续五项功能扩充几乎全部通过“新增类 + 注册一行”的增量方式平滑落地，印证了开闭原则与责任驱动设计的实际价值。
2. **可测试性本身就是优秀的架构设计指标**：为了编写无需修改全局状态、结果可复现的自动化测试，自然驱动出“UI 与逻辑分离”以及“`InputStream`/`PrintStream`/`Random` 依赖注入”两项高价值重构，同时让代码天然具备向 GUI 或网络多人端演进的架构弹性。
3. **严格静态门禁与自动化测试能够发现隐蔽缺陷**：无论是原始 `Game.java` 中位置错误的类级 Javadoc、隐藏在 `Parser` 中的 `Scanner` 泄漏与 EOF 崩溃，还是第 1 轮单元测试中暴露的 `enterRoom(null)` 契约不一致与空房间总重缺失问题，都证明“仅靠肉眼走查”远不足以保证软件质量，必须依托自动化测试与工具化门禁形成闭环。
4. **规范的版本管理使演进过程可追溯、可验证**：以小粒度主题分支、Conventional Commits 与 `--no-ff` 合并记录每一次架构决策、特性增量与缺陷修复，不仅便于个人复盘软件过程，也为团队协作与持续集成奠定了扎实的工程基础。
