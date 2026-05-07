package internal.schema

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable



@Serializable
enum class Role {
    @SerialName("system")
    SYSTEM,

    @SerialName("user")
    USER,

    @SerialName("assistant")
    ASSISTANT
}


// Message 代表上下文中传递的单条消息。用户给模型发送的消息，或者模型给用户发送的消息，统一称为上下文消息；
@Serializable
data class Message(
    val role: Role,
    val content: String = "",
    // 如果模型决定调用工具，此字段将被填充 (支持并行调用多个工具)
    val toolCalls: List<ToolCall> = emptyList(),
    // 如果这是对某个工具调用的响应，此字段必须填写，以告知模型上下文的关联性
    val toolCallId: String = ""
)

// ToolCall 代表模型请求调用某个具体的工具
@Serializable
data class ToolCall(
    val id: String,
    val name: String,
    val arguments: String
)


// ToolResult 代表工具在本地执行完毕后返回的物理结果
@Serializable
data class ToolResult(
    val toolCallId: String,
    val output: String,
    val isError: Boolean
)



// ToolDefinition 描述了一个大模型可以调用的工具元信息 (供模型理解工具有什么用)
@Serializable
data class ToolDefinition(
    val name: String,
    val description: String,
    val inputSchema: String
)
