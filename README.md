# 数字连线+1 (Number Link +1)

一个基于Android原生开发的数字连线益智游戏，玩家需要通过点击数字使相邻的相同数字连接起来并消除，获得高分。

## 功能特性

### 核心玩法
- **棋盘生成**：5×N的网格，随机生成2-10的数字
- **点我加一**：点击数字使其加1，伴随缩放动画
- **连线检测**：自动检测并高亮相连的3个及以上相同数字
- **计分系统**：每消除一个数字获得k×数字值的分数
- **行动点系统**：初始5个行动点，消除数字+1点，点击+1消耗1点
- **游戏结束**：当没有可移动的数字且行动点为0时游戏结束
- **重新开始**：随时重置游戏棋盘、分数和行动点

### 视觉与交互
- **自定义View**：使用Canvas绘制游戏棋盘
- **流畅动画**：数字点击缩放动画和消除粒子动画
- **音效反馈**：操作音效和游戏状态提示音效
- **触觉反馈**：支持设备振动反馈

## 技术栈

- **语言**：Kotlin
- **架构**：MVVM (Model-View-ViewModel)
- **UI组件**：
  - 自定义View (GameBoardView)
  - ConstraintLayout
  - LiveData
  - ViewModel + SavedStateHandle
- **动画**：Property Animations (ObjectAnimator)
- **音效**：SoundPool
- **数据持久化**：SharedPreferences
- **依赖注入**：无（简化实现）

## 安装与运行

### 环境要求
- Android Studio Hedgehog或更高版本
- Android SDK 36 (Android 15)
- Kotlin 1.9.0或更高版本
- Gradle 8.1.3或更高版本

### 安装步骤
1. 克隆仓库到本地
   ```bash
   git clone https://github.com/yourusername/numberlinkandroid.git
   ```

2. 打开Android Studio，选择"Open an existing project"

3. 导航到克隆的项目目录，点击"OK"

4. 等待项目同步完成

5. 连接Android设备或启动模拟器

6. 点击"Run"按钮运行应用

## 项目结构

```
app/src/main/java/com/bugmuxi/numberlinkandroid/
├── data/
│   ├── model/
│   │   └── Tile.kt          # 游戏方块数据模型
│   ├── util/
│   │   ├── GameDataStore.kt # 数据持久化工具
│   │   ├── LinkSolver.kt    # 连线检测算法
│   │   └── SoundManager.kt  # 音效管理
│   └── viewmodel/
│       └── GameViewModel.kt # 游戏逻辑和状态管理
├── ui/
│   ├── theme/               # 主题相关文件
│   └── view/
│       └── GameBoardView.kt # 游戏棋盘自定义视图
└── GameActivity.kt          # 主活动类
```

## 核心算法

### 连线检测算法
使用深度优先搜索(DFS)算法检测相邻的相同数字：
- 从当前选中的方块开始
- 向四个方向（上、下、左、右）搜索
- 标记已访问的方块
- 收集符合条件的连续相同数字

### 游戏逻辑流程
1. 初始化棋盘和游戏状态
2. 处理用户点击事件
3. 更新数字和行动点
4. 检测并处理可消除的连线
5. 更新分数和游戏状态
6. 检查游戏结束条件

## 开发计划

### MVP阶段（已完成）
- ✅ 核心游戏玩法实现
- ✅ 基本UI界面
- ✅ 游戏逻辑和状态管理
- ✅ 动画和音效反馈

### 体验优化阶段
- ⏳ 游戏难度递进机制
- ⏳ 成就系统
- ⏳ 排行榜功能
- ⏳ 更丰富的动画效果

### 运营阶段
- ⏳ 广告集成
- ⏳ 数据分析
- ⏳ 用户反馈收集

## 许可证

MIT License

## 贡献

欢迎提交Issue和Pull Request来帮助改进这个项目！

## 联系方式

如有问题或建议，请通过以下方式联系：
- GitHub Issues: [项目Issues页面](https://github.com/yourusername/numberlinkandroid/issues)

---

Enjoy the game! 🎮