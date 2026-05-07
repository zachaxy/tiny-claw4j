package moc

import internal.provider.LLMProvider
import internal.schema.Message
import internal.schema.Role
import internal.schema.ToolCall
import internal.schema.ToolDefinition

class MockProvider : LLMProvider {
    private var turn = 0

    override fun generate(
        messages: List<Message>,
        availableTools: List<ToolDefinition>
    ): Message? {
        // 如果工具列表为空，说明这是引擎发起的 Phase 1: Thinking 阶段
        if (availableTools.isEmpty()) {
            return Message(
                Role.ASSISTANT,
                "【推理中】目标是检查文件。我不能直接盲猜，我需要先调用 bash 工具执行 ls 命令，看看当前目录下有什么，然后再做定夺。"
            )
        }

        turn++
        return if (turn == 1) {
            Message(
                role = Role.ASSISTANT,
                content = "我要执行我刚才计划的步骤了。",
                toolCalls = listOf(
                    ToolCall(
                        id = "call_123",
                        name = "bash",
                        arguments = """{"command": "ls -la"}"""
                    )
                )
            )
        } else {
            Message(
                role = Role.ASSISTANT,
                content = "我看到了文件列表，里面包含一个 tiny-claw 工程，任务完成！"
            )
        }
    }
}