package org.jj.ahocorasick

data class Match(
    val keyword: String,
    val start: Int,
    val end: Int,
)
