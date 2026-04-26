package internal.engine

import internal.provider.LLMProvider
import internal.schema.Message
import internal.schema.Role
import internal.tools.ToolsRegistry

/**
 * AgentEngine 是微型 OS 的核心驱动
 */
class AgentEngine(
    private val provider: LLMProvider,
    private val registry: ToolsRegistry,
    private val workDir: String
) {
    /**
     * Run 启动 Agent 的生命周期
     */
    fun run(userPrompt: String) {
        println("[Engine] 引擎启动，锁定工作区: $workDir")

        // 1. 初始化会话的 Context (上下文内存)
        // 在真实的场景中，这里会由动态 Prompt 组装器加载 AGENTS.md。目前我们先硬编码。
        val contextHistory = mutableListOf(
            Message(
                role = Role.SYSTEM,
                content = "You are tiny-claw, an expert coding assistant. You have full access to tools in the workspace."
            ),
            Message(
                role = Role.USER,
                content = userPrompt
            )
        )

        var turnCount = 0

        // 2. The Main Loop: 心跳开始 (标准的 ReAct 循环)
        while (true) {
            turnCount++
            println("========== [Turn $turnCount] 开始 ==========")

            // 获取当前挂载的所有工具定义
            val availableTools = registry.getAvailableTools()

            // 向大模型发起推理请求 (包含 Reasoning)
            println("[Engine] 正在思考 (Reasoning)...")
            val responseMsg = provider.generate(contextHistory, availableTools) ?: throw RuntimeException("模型生成失败")

            // 将模型的响应完整追加到上下文历史中
            contextHistory.add(responseMsg)

            // 如果模型回复了纯文本，打印出来 (这通常是它的思考过程，或是最终结果)
            if (responseMsg.content.isNotEmpty()) {
                println("🤖 模型: ${responseMsg.content}")
            }

            // NOTE：3. 退出条件判断
            // 如果模型没有请求任何工具调用，说明它认为任务已经完成，跳出循环。
            if (responseMsg.toolCalls.isEmpty()) {
                println("[Engine] 任务完成，退出循环。")
                break
            }

            // 4. 如果模型说要调用哪些工具，则执行行动 (Action) 与 获取观察结果 (Observation)
            println("[Engine] 模型请求调用 ${responseMsg.toolCalls.size} 个工具...")

            for (toolCall in responseMsg.toolCalls) {
                println("  -> 🛠️ 执行工具: ${toolCall.name}, 参数: ${toolCall.arguments}")

                // 通过 ToolsRegistry 路由并执行底层工具
                val result = registry.execute(toolCall)

                if (result.isError) {
                    println("  -> ❌ 工具执行报错: ${result.output}")
                } else {
                    println("  -> ✅ 工具执行成功 (返回 ${result.output.length} 字节)")
                }

                // NOTE：将工具执行的观察结果 (Observation) 封装为 User Message 追加到上下文中
                // 注意：ToolCallID 必须携带！这是维系大模型推理链条的关键；工具返回的结果也被任务是 User Message
                val observationMsg = Message(
                    role = Role.USER,
                    content = result.output,
                    toolCallId = toolCall.id
                )
                contextHistory.add(observationMsg)
            }

            // 循环回到开头，模型将带着新加入的 Observation 继续它的下一轮思考...
        }
    }
}
