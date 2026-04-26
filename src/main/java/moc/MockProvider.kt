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
        turn++
        return if (turn == 1) {
            Message(
                role = Role.ASSISTANT,
                content = "让我来看看当前目录下有什么文件。",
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