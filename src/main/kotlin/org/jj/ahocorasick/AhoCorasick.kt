package org.jj.ahocorasick

class AhoCorasick internal constructor(
    private val root: TrieNode = TrieNode(),
    private val ignoreCase: Boolean = true,
) {

    fun search(text: String): List<Match> = searchSequence(text).toList()

    fun searchSequence(text: String): Sequence<Match> = sequence {
        var node = root
        for (i in text.indices) {
            val ch = if (ignoreCase) text[i].lowercaseChar() else text[i]

            while (node !== root && ch !in node.children) {
                node = node.failureLink ?: root
            }
            node = node.children[ch] ?: root

            var temp: TrieNode? = node
            while (temp != null && temp !== root) {
                for (entry in temp.output) {
                    yield(Match(entry.keyword, i + 1 - entry.normalizedLength, i + 1))
                }
                temp = temp.dictionaryLink
            }
        }
    }

    fun containsAny(text: String): Boolean = searchSequence(text).any()

    companion object {
        fun builder(ignoreCase: Boolean = false): AhoCorasickBuilder =
            AhoCorasickBuilder(ignoreCase)

        fun of(keywords: Collection<String>, ignoreCase: Boolean = false): AhoCorasick =
            builder(ignoreCase).addKeywords(keywords).build()
    }
}
