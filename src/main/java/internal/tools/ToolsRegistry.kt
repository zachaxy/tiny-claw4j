package internal.tools

import internal.schema.ToolCall
import internal.schema.ToolDefinition
import internal.schema.ToolResult

/**
 * Registry 定义了工具的注册与分发执行接口
 */
interface ToolsRegistry {
    /**
     * GetAvailableTools 返回当前系统挂载的所有可用工具的 Schema
     * 文件读、写、shell 等命令
     */
    fun getAvailableTools(): List<ToolDefinition>

    /**
     * Execute 实际执行模型发出的工具请求，并返回结果
     */
    fun execute(call: ToolCall): ToolResult
}
