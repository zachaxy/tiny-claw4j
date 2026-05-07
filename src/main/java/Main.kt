package main

import internal.engine.AgentEngine
import moc.MockProvider
import moc.MockRegistry
import java.io.File


fun main() {
    val workDir = File("").absolutePath

    val provider = MockProvider()
    val registry = MockRegistry()

    val eng = AgentEngine(provider, registry, workDir)

    try {
        eng.run("帮我检查当前目录的文件")
    } catch (e: Exception) {
        println("引擎崩溃: ${e.message}")
    }
}

/***************************************************************
[Engine] 引擎启动，锁定工作区: /Users/zhangxin/IdeaProjects/tiny-claw
[Engine] 慢思考模式
========== [Turn 1] 开始 ==========
[Engine][Phase 1] 剥夺工具访问权，强制进入慢思考与规划阶段...
🧠[内部思考]: 【推理中】目标是检查文件。我不能直接盲猜，我需要先调用 bash 工具执行 ls 命令，看看当前目录下有什么，然后再做定夺。
[Engine][Phase 2] 恢复工具挂载，等待模型采取行动...
🤖 [对外回复]: 我要执行我刚才计划的步骤了。
[Engine] 模型请求调用 1 个工具...
  -> 🛠️ 执行工具: bash, 参数: {"command": "ls -la"}
  -> ✅ 工具执行成功 (返回 51 字节)
========== [Turn 2] 开始 ==========
[Engine][Phase 1] 剥夺工具访问权，强制进入慢思考与规划阶段...
🧠[内部思考]: 【推理中】目标是检查文件。我不能直接盲猜，我需要先调用 bash 工具执行 ls 命令，看看当前目录下有什么，然后再做定夺。
[Engine][Phase 2] 恢复工具挂载，等待模型采取行动...
🤖 [对外回复]: 我看到了文件列表，里面包含一个 tiny-claw 工程，任务完成！
[Engine] 模型未请求调用工具，任务宣告完成。


 移动进行了两次循环？
 第一次：慢循环：


 第二次：执行循环：


 注意区分 mainloop 的循环次数和模型的对话次数不是一回事
 ***************************************************************/