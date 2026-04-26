package internal.provider

import internal.schema.Message
import internal.schema.ToolDefinition

interface LLMProvider {

    /**
     * Generate 生成模型的响应
     * @param messages 向模型输入的消息
     * @param availableTools 向模型提供的工具列表
     * @return 模型生成的消息
     */
    fun generate(
        messages: List<Message>,
        availableTools: List<ToolDefinition>
    ): Message?
}