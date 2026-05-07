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
    private val workDir: String,
    private val enableThinking: Boolean = true
) {
    /**
     * Run 启动 Agent 的生命周期
     */
    fun run(userPrompt: String) {
        println("[Engine] 引擎启动，锁定工作区: $workDir")
        val currentThingMode = if (enableThinking) "慢思考模式" else "快速模式"
        println("[Engine] $currentThingMode")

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

            // ====================================================================
            // Phase 1: 慢思考阶段 (Thinking) - 剥夺工具，强制规划
            // ====================================================================
            if (enableThinking) {
                println("[Engine][Phase 1] 剥夺工具访问权，强制进入慢思考与规划阶段...")
                val thinkingMsg = provider.generate(contextHistory, emptyList()) ?: throw RuntimeException("Thinking 阶段生成失败")
                if (thinkingMsg.content.isNotEmpty()) {
                    contextHistory.add(thinkingMsg)
                    // TODO: 企业大多隐藏思考过程，只显示最终结果
                    println("🧠[内部思考]: ${thinkingMsg.content}")
                }
            }

            // ====================================================================
            // Phase 2: 行动阶段 (Action) - 恢复工具，顺着规划执行
            // ====================================================================
            println("[Engine][Phase 2] 恢复工具挂载，等待模型采取行动...")
            // 此时的 contextHistory 中已经包含了上一阶段模型自己的 Thinking Trace。
            // 模型会顺着自己的逻辑，结合恢复的 availableTools 发起精准的工具调用。
            // actionResp, err := e.provider.Generate(ctx, contextHistory, availableTools) if err != nil { return fmt.Errorf("Action 阶段生成失败: %w", err) }
            val actionMsg = provider.generate(contextHistory, availableTools) ?: throw RuntimeException("Action 阶段生成失败")
            if (actionMsg.content.isNotEmpty()) {
                contextHistory.add(actionMsg)
                println("🤖 [对外回复]: ${actionMsg.content}")
            }



            // NOTE：3. 退出条件判断
            // 如果模型没有请求任何工具调用，说明它认为任务已经完成，跳出循环。
            if (actionMsg.toolCalls.isEmpty()) {
                println("[Engine] 模型未请求调用工具，任务宣告完成。")
                break
            }

            // 4. 如果模型说要调用哪些工具，则执行行动 (Action) 与 获取观察结果 (Observation)
            println("[Engine] 模型请求调用 ${actionMsg.toolCalls.size} 个工具...")

            for (toolCall in actionMsg.toolCalls) {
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
