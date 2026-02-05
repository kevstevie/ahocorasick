package org.jj.ahocorasick

internal class TrieNode {
    private val _children: MutableMap<Char, TrieNode> = mutableMapOf()
    private val _output: MutableList<KeywordEntry> = mutableListOf()

    val children: Map<Char, TrieNode> get() = _children
    val output: List<KeywordEntry> get() = _output

    var failureLink: TrieNode? = null
    var dictionaryLink: TrieNode? = null

    internal fun getOrAddChild(ch: Char): TrieNode =
        _children.getOrPut(ch) { TrieNode() }

    internal fun addOutput(entry: KeywordEntry) {
        _output.add(entry)
    }
}

internal data class KeywordEntry(
    val keyword: String,
    val normalizedLength: Int,
)
