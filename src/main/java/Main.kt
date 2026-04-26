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
