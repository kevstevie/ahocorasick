package org.jj.ahocorasick

import java.util.LinkedList

class AhoCorasickBuilder internal constructor(
    private val ignoreCase: Boolean = false,
) {
    private val root = TrieNode()
    private val keywords = mutableSetOf<String>()
    private var built = false

    fun addKeyword(keyword: String): AhoCorasickBuilder {
        require(keyword.isNotEmpty()) { "Keyword must not be empty" }
        check(!built) { "Builder has already been used to build an AhoCorasick instance" }
        if (!keywords.add(keyword)) return this

        val key = if (ignoreCase) keyword.lowercase() else keyword
        var node = root
        for (ch in key) {
            node = node.getOrAddChild(ch)
        }
        node.addOutput(KeywordEntry(keyword, key.length))
        return this
    }

    fun addKeywords(keywords: Collection<String>): AhoCorasickBuilder {
        keywords.forEach { addKeyword(it) }
        return this
    }

    fun build(): AhoCorasick {
        check(!built) { "Builder has already been used to build an AhoCorasick instance" }
        buildFailureLinks()
        buildDictionaryLinks()
        built = true
        return AhoCorasick(root, ignoreCase)
    }

    private fun buildFailureLinks() {
        val queue = LinkedList<TrieNode>()
        for (child in root.children.values) {
            child.failureLink = root
            queue.add(child)
        }

        while (queue.isNotEmpty()) {
            val current = queue.poll()
            for ((ch, child) in current.children) {
                queue.add(child)
                var fallback = current.failureLink
                while (fallback != null && ch !in fallback.children) {
                    fallback = fallback.failureLink
                }
                child.failureLink = fallback?.children?.get(ch) ?: root
            }
        }
    }

    private fun buildDictionaryLinks() {
        val queue = LinkedList<TrieNode>()
        for (child in root.children.values) {
            child.dictionaryLink = null
            queue.add(child)
        }

        while (queue.isNotEmpty()) {
            val current = queue.poll()
            for (child in current.children.values) {
                queue.add(child)
            }
            val fail = current.failureLink ?: continue
            current.dictionaryLink = if (fail.output.isNotEmpty()) fail else fail.dictionaryLink
        }
    }
}
