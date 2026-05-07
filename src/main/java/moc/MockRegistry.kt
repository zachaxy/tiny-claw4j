package moc

import internal.schema.ToolCall
import internal.schema.ToolDefinition
import internal.schema.ToolResult
import internal.tools.ToolsRegistry

class MockRegistry : ToolsRegistry {
    override fun getAvailableTools(): List<ToolDefinition> {
        return listOf(
            ToolDefinition("bash", "","")
        )
    }

    override fun execute(call: ToolCall): ToolResult {
        return ToolResult(
            toolCallId = call.id,
            output = "-rw-r--r--  1 user group  234 Oct 24 10:00 main.go\n",
            isError = false
        )
    }
}