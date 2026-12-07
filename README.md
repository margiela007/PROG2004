# PROG2004 A2 主题公园游乐设施与游客管理系统

---

## 1. 如何运行

环境：JDK 8 及以上（本样例在 JDK 26 上编译运行验证通过），无任何第三方依赖。


```bat
cd A2-sample
javac -d out src\*.java
java -cp out AssignmentTwo
```

生成 Javadoc。

```bat
javadoc -Xdoclint:none -d docs -encoding UTF-8 src\*.java
```

运行后会在当前目录生成 `A2-park-data.csv` 和 `A2-park-corrupt.csv`，用来演示 Part 7 的保存、恢复和容错。
完整控制台输出已保存在 [`run-output-utf8.txt`](run-output-utf8.txt)。

---

## 2. 文件结构

| 文件 | 职责 | 对应 Part |
|---|---|---|
| `AssignmentTwo.java` | 含 `main`，用 8 段注释分别演示 1–8 部分 | 全部 |
| `Person.java` | 抽象基类：id（纯数字校验）、name、age，构造时校验、无 setter | 1 |
| `Visitor.java` | 游客：票种、身高；`Comparable` 按年龄排序；`equals/hashCode` 按 id | 1、4、6 |
| `Staff.java` | 员工：角色、班次；`performInspection(Inspectable)` | 1、2 |
| `Inspectable.java` | 可检查对象契约（与"是不是景点"完全解耦） | 2 |
| `Attraction.java` | 抽象基类：id、名称、等待队列、参观历史、操作员、每轮人数、轮次；模板方法 `runCycle()` | 2–5 |
| `Ride.java` | 游乐设施：`extends Attraction`、`implements Inspectable`；有排队才跑 | 2–5 |
| `Show.java` | 演出：`extends Attraction`；有操作员就跑（空场也算一轮） | 2–5 |
| `Toilet.java` | 厕所：只是设施、不是景点，但 `implements Inspectable` | 2 |
| `NameThenAgeComparator.java` | 独立的 `Comparator`：先姓名、再年龄 | 4 |
| `Park.java` | 管理全部景点：`Map` 按 id 直接查找、统计座位数、统计去重游客 | 6 |
| `VisitorTally.java` | 全园共享计数，`synchronized` 保证并发正确 | 8 |
| `AttractionCycleTask.java` | `Runnable`：让一个景点跑若干轮并累加计数 | 8 |
| `ParkStorage.java` | 文本文件保存/读取：`File` 路径检查、`BufferedReader`/`BufferedWriter`、`try-with-resources`、先校验后重建 | 7 |
| `ParkLoadException.java` | 检查型异常，携带一次读取中发现的全部问题 | 7 |

---

## 3. 类关系

```
Person (abstract)                       Inspectable (interface)
├── Staff                                  ├── Ride   (同时 extends Attraction)
└── Visitor (Comparable<Visitor>)          └── Toilet

Attraction (abstract)
├── Ride   implements Inspectable
└── Show
```

关键点：

- `Ride` **同时**是 `Attraction` 和 `Inspectable`；`Toilet` **只是** `Inspectable`。
  这就是为什么"可检查"必须用接口，而不能放进 `Attraction` 里——否则厕所没法复用。
- `Attraction` 是 `abstract`，并且没有抽象子类之外的构造入口，所以无法创建"四不像"的通用景点。
- `runCycle()` 在 `Attraction` 中是 `final` 模板方法：查规则 → 从队首取人 → 写入历史 → 轮次 +1 → 打日志。
  子类只覆盖 `blockingReason()` 提供"本轮能不能开"的规则：
  - 基类规则：必须有操作员、且未因检查关闭；
  - `Ride` 追加：队列不能为空；
  - `Show` 不追加：空场也照演。

### Module 3 概念对照（Brief 的 Part 1–2 要求 "according to Module 3"）

| Module 3 概念 | 样例中的位置 | 说明 |
|---|---|---|
| 继承（review） | `Person → Staff/Visitor`、`Attraction → Ride/Show`，构造里用 `super(...)` 向上传参 | 子类只写自己新增的状态 |
| 多态 | `main` 里 `List<Person>` 循环调用 `describeRole()`；`Attraction` 引用调用 `runCycle()`；`Inspectable` 参数接收 `Ride`/`Toilet` | 同一个调用，不同实现 |
| 抽象类 | `Person`、`Attraction` | 不能 `new`，强制使用具体子类 |
| 抽象方法 | `Person.describeRole()` | 父类只声明，`Staff`/`Visitor` 必须给出自己的实现 |
| 接口（capability） | `Inspectable` | `Ride` 同时继承 `Attraction` + 实现接口；`Toilet` 只实现接口 |
| `super.toString()` 复用 | `Staff`/`Visitor`、`Ride`/`Show` 的 `toString()` | 公共部分只在父类格式化一次，子类追加自己的字段 |
| `equals()`/`hashCode()` | `Visitor`、`Staff` 都按 id 重写 | `HashSet` 去重、`Collections.contains` 都依赖它 |
| 构造重载 + `this(...)` + 命名常量 | `Visitor` 的 3 参/5 参构造、`Staff` 的 4 参/5 参构造；`DEFAULT_TICKET`、`DEFAULT_SHIFT` | 短构造委托长构造，默认值不硬编码 |
| `instanceof` + 强转 | `ParkStorage.writeAttraction(...)` 按 `Ride`/`Show` 写不同字段 | 存盘必须知道具体类型；运行期"有没有某种能力"用接口判断更稳 |
| 封装 | private 字段 + 构造校验 + 无 setter | 外部只能读，不能把对象改成非法状态 |

`Queue`/`ArrayDeque`、`ArrayList`、`HashMap`、`HashSet`、`Iterator`（Module 4）、文件 I/O（Module 5）、线程池与 `synchronized`（Module 6）
只出现在 Part 3–8，正好对应 Brief 里各 Part 标注的 Module——Module 3 的样例代码没有提前用后面的内容。

### Module 4 概念对照（Brief 的 Part 3–6 要求 "according to Modules 3–4"）

| Module 4 概念 | 样例中的位置 | 说明 |
|---|---|---|
| `Collection` 体系 | `List`（历史）、`Queue`（队列）、`Set`（去重）、`Map`（查景点） | 四个接口各司其职，不混用 |
| `List` + `ArrayList` | `Attraction.visitHistory` | 只追加、允许重复、按服务顺序保留 |
| `Queue` + `ArrayDeque` | `Attraction.waitingLine`（`offer` / `poll` / `peek` 语义） | 课程明确不用 `Stack`、不用 `LinkedList` 做队列 |
| `Set` + `HashSet` | `Park.distinctVisitors()` | 依赖 `Visitor.equals/hashCode` 实现去重 |
| `Map` + `HashMap` | `Park.attractions` | 按 id 直接取，不遍历查找 |
| `Iterator` | `Attraction.printThroughIterator(Iterator<Visitor>, ...)` | 一个方法同时服务队列、历史、排序后的副本；遍历只依赖 `Iterator` 接口 |
| `Comparable` / `Comparator` | `Visitor.compareTo`、`NameThenAgeComparator` | 一种天然顺序 + 一种独立顺序 |
| `Collections` 工具类 | `Collections.sort`、`Collections.unmodifiableList` | 排序与只读视图，不暴露内部集合 |



## 4. 八个 Part 的实现要点与评分点

| Part | 要求 | 样例中的实现 | 权重 |
|---|---|---|---|
| 1 | 员工/游客类、数字 id、按年龄排序 | `Person` 抽象类 + 构造校验；`Visitor implements Comparable`；`Collections.sort` | 5% |
| 2 | 景点家族 + Toilet + 可检查契约 | `Attraction` 抽象基类；`Ride`/`Show`；`Inspectable` 接口；`staff.performInspection(...)` | 15% |
| 3 | 等待队列 FIFO、无上限 | `Queue<Visitor>` + `ArrayDeque`，`offer/poll/peek`，用 `Iterator` 按加入顺序打印 | 7.5% |
| 4 | 参观历史、判重、两种排序 | `ArrayList<Visitor>`（允许重复）；`contains` 判重；`Collections.sort` 按年龄、`NameThenAgeComparator` 按姓名+年龄 | 7.5% |
| 5 | 单轮运营、拒绝原因、轮次统计 | `runCycle()` 模板方法；`Ride` 三种拒绝理由；`Show` 空场照跑；`cyclesRun` | 12.5% |
| 6 | 全园管理、按 id 查、座位数、去重游客 | `Park`：`HashMap<String, Attraction>`；`HashSet<Visitor>` 去重 | 7.5% |
| 7 | 保存/恢复、坏文件容错 | `ParkStorage`：`File` + `BufferedReader`/`BufferedWriter` + `try-with-resources`；坏行收集后抛检查型 `ParkLoadException`（all-or-nothing） | 15% |
| 8 | 并发运行、全园共享计数 | `ExecutorService` 固定线程池（大小 = min(景点数, CPU 核数)）+ `Runnable`；`VisitorTally.synchronized`；`shutdown` + `awaitTermination` | 10% |


---

## 5. 为什么选这些集合

| 需求 | 选择 | 理由 |
|---|---|---|
| 排队，先到先服务，无上限 | `Queue<Visitor>`（`ArrayDeque`） | 课程明确推荐用 `ArrayDeque` 而不是 `Stack`/`LinkedList`：单块可扩容数组、两端操作快、内存更省；`offer/poll` 是 Queue 的标准方法 |
| 参观历史，有顺序、允许重复、只追加 | `ArrayList<Visitor>` | 尾部追加 O(1)，按索引遍历方便；题目明确允许同一游客多次出现 |
| 全园游客去重 | `HashSet<Visitor>` | `Visitor.equals/hashCode` 按 id，天然去重且查找 O(1) |
| 按 id 直接查景点 | `HashMap<String, Attraction>` | 键值映射，一步定位；`Map` 不保证遍历顺序，所以报表只按 id 输出、不依赖顺序 |
| 按年龄排序 | `Visitor implements Comparable` | 这是游客"天然"的顺序，写在类里最自然 |
| 按姓名+年龄排序 | 独立 `Comparator` 类 | 第二种顺序与年龄无关，不该塞进 `Visitor`；独立类也便于复用和讲解 |

---

## 6. Part 7 的文件格式

一行一条记录，第一个字段是记录类型，逗号分隔：

```
# PROG2004 A2 park backup
PARK,Backup Park
ATTRACTION,RIDE,R-20,Log Flume,Water Ride,2
OPERATOR,3001,Sam Lee,34,Ride Operator
QUEUE,1001,Alice Chen,22,General Admission,0
HISTORY,1003,Chloe Martin,27,General Admission,0
ATTRACTION,SHOW,S-20,Circus Night,The Flying Fleet,30,2
```

- `ATTRACTION,RIDE,id,name,rideType,每轮人数`
- `ATTRACTION,SHOW,id,name,performer,时长,每轮人数`
- `OPERATOR,id,name,age,role`（可选；没有就表示无人操作）
- `QUEUE,...` / `HISTORY,...`：游客的 id、姓名、年龄、票种、身高

容错行为（`main` 中都有演示）：

| 情况 | 行为 |
|---|---|
| 文件不存在 / 打不开 | `load()` 抛 `ParkLoadException`；它不打印、不决定，由调用方选择怎么办（样例里选择继续运行） |
| 某行字段数不对 | 把行号和原因记进问题列表，**继续读完整个文件**，最后一次性报告 |
| 数字字段非法 | `NumberFormatException` 同样被收集，不中断读取 |
| 未知记录类型 / 记录出现在 `ATTRACTION` 之前 | `IllegalArgumentException`，同样收集 |
| 存在任意坏行 | 整个加载失败，**不返回任何园区**——不会悄悄少几条数据 |
| 保存目录不存在 / 不可写 | `save()` 抛 `IOException`，由调用方处理 |
| 读写中途异常 | `try-with-resources` 保证流一定被关闭 |

**为什么是 all-or-nothing，而不是“跳过坏行继续”？** 这份文件里记录之间是有依赖的：
`OPERATOR` / `QUEUE` / `HISTORY` 都挂在前一条 `ATTRACTION` 上，一条坏掉的 `ATTRACTION` 会让后面的记录挂到错误的景点上。
所以“跳过坏行”得到的不是“少了几个景点的同一个园区”，而是**另一个园区**，而返回的对象不会告诉调用方这件事。
Module 5.3 给的判据也在这里：记录彼此独立（日志、传感器读数）才适合跳过继续；跨引用的对象图适合 all-or-nothing。
如果将来要给日志类文件做导入，可以另写一个 `loadTolerant()` 明确表达“坏行只损失它自己”。


---

## 7. Part 8 的并发设计

```java
ExecutorService pool = Executors.newFixedThreadPool(3);
for (Attraction a : park.getAttractions()) {
    pool.submit(new AttractionCycleTask(a, 4, tally, 40));
}
pool.shutdown();
pool.awaitTermination(2, TimeUnit.MINUTES);
```

- 用**线程池**而不是手动 `new Thread(...)`：Brief 明确提示了"ready-made way to hand all the attractions' work to a pool of worker threads"。
- `awaitTermination` 保证主线程等所有景点跑完再报总数。
- `VisitorTally.addServed` / `getTotalServed` 都是 `synchronized`：多个线程同时 `total += n` 会丢更新，加锁后最终计数正确。
- `AttractionCycleTask` 里 `Thread.sleep` 只是为了在控制台看到交替执行的输出；`InterruptedException` 被捕获并恢复中断标志。
- 校验方式：全园新增座位数 = 共享计数（输出中 `totals agree: true`）。

### Module 5 概念对照（Brief 的 Part 7 要求 "according to Module 5"）

| Module 5 概念 | 样例中的位置 | 说明 |
|---|---|---|
| `File` 只是路径 | `ParkStorage.describeFile()`、`isFileReadable()` | 能看 name / absolutePath / exists / isDirectory / canRead / length，但读不到一个字符 |
| `FileReader` + `BufferedReader` | `ParkStorage.load()` | 低层流套高层流，`readLine()` 逐行读 |
| `FileWriter` + `BufferedWriter` | `ParkStorage.save()`、`writeLine()` | `write(...)` + `newLine()`，和读入方向对称 |
| `try-with-resources` | `save()`、`load()`、`writeCorruptedFile()` | 任何退出路径（包括抛异常）都关闭流 |
| 检查型异常 | `IOException`（保存）、`ParkLoadException`（加载） | 编译器强制调用方处理；`load()` 不打印、不决定 |
| 自定义异常携带数据 | `ParkLoadException.getProblems()` | 一次报出全部坏行，而不是报第一行就停 |
| null vs 值错误 | `Objects.requireNonNull(...)` + `IllegalArgumentException` | 约定：缺参数 → NPE；参数存在但非法 → IAE |
| all-or-nothing | `load()` 先收集到局部集合，校验通过才 `new Park(...)` | 失败时没有任何半成品园区逃出去 |

> 与 Module 5.3 的对应：`ParkStorage` 扮演 `ShopIO`，`load()` 里的“先收集、最后统一重建”对应 `Shop.restore(...)` 的单门重建；
> `ParkLoadException` 对应 `ShopLoadException`，都是检查型异常 + 携带问题列表。

### Module 6 概念对照（Brief 的 Part 8 要求 "according to Module 6"）

| Module 6 概念 | 样例中的位置 | 说明 |
|---|---|---|
| `Runnable` | `AttractionCycleTask implements Runnable` | 任务和领域对象分开：`Attraction` 不继承 `Thread`、也不实现 `Runnable`，那个单继承槽位留给业务模型 |
| `Thread` 类 | `Thread.currentThread().getName()`、`Thread.sleep(...)`、中断标志 | 只用了当前线程和阻塞/中断能力，没有手动 `new Thread(...)` |
| 线程池 | `Executors.newFixedThreadPool(poolSize)` | 固定池；大小 = `min(景点数, CPU 核数)`，对应 6.2 的“按硬件定大小” |
| `shutdown()` / `awaitTermination` | Part 8 | 先不再接新任务，再等全部完成；这是 `join()` 的线程池版本 |
| 共享状态的问题 | `VisitorTally` | 不加锁时 `total += n` 是“读—改—写”，会丢更新 |
| `synchronized` | `VisitorTally.addServed` / `getTotalServed` | 写和读都加锁，保证最终计数正确、读到的值一致 |
| 检查型 `InterruptedException` | `AttractionCycleTask.run()`、`awaitTermination` | 捕获并 `Thread.currentThread().interrupt()` 恢复中断标志 |
| `ReentrantLock` | 未使用（README 说明取舍） | 计数器场景 `synchronized` 更简单；Lock 的 `unlock()` 必须放 `finally`，适合需要 `tryLock`/超时/读写锁的场景 |

**不加锁到底会怎样？** 假设共享总数是 5，两个景点同各服务 2 人：

```
线程 A：读 total = 5
线程 B：读 total = 5          ← 两个线程读到同一个旧值
线程 A：写 5 + 2 = 7
线程 B：写 5 + 2 = 7          ← A 的更新被覆盖，丢了 2
最终 total = 7，实际应该是 9
```

`VisitorTally` 的两个方法都加 `synchronized` 后，同一时刻只有一个线程能读或改，A 写完 B 才会读到 7，最终 9。
（只给写方法加锁不够：读方法也要锁，否则可能读到写了一半的中间状态。）

**为什么用固定池而不是 `newCachedThreadPool()`？** 缓存池在任务多时会不断创建线程、没有上限，可能把内存和 CPU 打满；园区的景点数和工作量是可预期的，固定池能把并发上限控制住。

**为什么不用 `join()`？** `join()` 适合 6.1 里手动 `start()` 的线程；用线程池后没有单独的 `Thread` 对象可 `join`，`awaitTermination` 就是等价做法。

**为什么不用 `ReentrantLock`？** 课程 6.3 的结论是：`synchronized` 自动释放、基本场景更安全；`Lock` 的价值在 `tryLock()`、超时、跨方法释放和读写锁。这里的共享计数没有这些需求，所以选简单的。


---

