package com.hanz.hza.dialogue

import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.util.RandomSource
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

object SurvivorDialogues {

    private val LOGGER: Logger = LogManager.getLogger()

    data class Option(val label: String, val response: String)

    class Node {
        var id: String = ""
        var category: String = ""
        var availability: String = "any"
        var opening: String = ""
        val options: MutableList<Option> = ArrayList()
    }

    private var cached: MutableList<Node>? = null

    fun all(server: MinecraftServer): List<Node> {
        val c = cached
        if (c != null) return c
        val list: MutableList<Node> = ArrayList()
        val manager = server.resourceManager
        val keys: Set<ResourceLocation> = manager.listResources("dialogues") { p -> p.path.endsWith(".txt") }.keys
        LOGGER.info("[HZA] Dialogue scan found {} file(s): {}", keys.size, keys)
        for (key in keys) {
            try {
                manager.getResource(key).get().open().use { input ->
                    parse(BufferedReader(InputStreamReader(input, StandardCharsets.UTF_8)), list)
                }
            } catch (e: Exception) {
                LOGGER.warn("[HZA] Failed to read dialogue file {}", key, e)
            }
        }
        LOGGER.info("[HZA] Parsed {} dialogue nodes", list.size)
        if (!list.isEmpty()) cached = list
        return list
    }

    private fun parse(reader: BufferedReader, out: MutableList<Node>) {
        var cur: Node? = null
        var pendingLabel: String? = null
        val labelRegex = Regex("^\\d+\\.\\s.*")
        while (true) {
            val raw = reader.readLine() ?: break
            val line = raw.trim()
            if (line.isEmpty() || line.startsWith("---") || line.startsWith("===")) continue
            if (line.startsWith("[") && line.endsWith("]")) {
                val created = Node()
                created.id = line.substring(1, line.length - 1)
                out.add(created)
                cur = created
                pendingLabel = null
                continue
            }
            val node = cur ?: continue
            if (line.startsWith("Category:")) {
                node.category = line.substring(9).trim()
            } else if (line.startsWith("Availability:")) {
                node.availability = line.substring(13).trim()
            } else if (line.startsWith("Survivor:")) {
                val text = line.substring(9).trim()
                if (pendingLabel != null) {
                    node.options.add(Option(pendingLabel, text))
                    pendingLabel = null
                } else if (node.opening.isEmpty()) {
                    node.opening = text
                }
            } else if (line.matches(labelRegex)) {
                pendingLabel = line.substring(line.indexOf('.') + 1).trim()
            }
        }
    }

    fun pick(random: RandomSource, recruited: Boolean, lastId: String?): Node? {
        val pool: MutableList<Node> = ArrayList()
        for (n in cached!!) {
            if (n.opening.isEmpty() || n.options.isEmpty()) continue
            val ok = "any" == n.availability
                    || (if (recruited) "recruited" == n.availability else "unrecruited" == n.availability)
            if (ok && n.id != lastId) pool.add(n)
        }
        if (pool.isEmpty()) return null
        return pool[random.nextInt(pool.size)]
    }
}
