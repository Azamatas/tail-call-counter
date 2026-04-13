//simple lexer
fun tokenize(text: String): List<String> {
    val tokens = mutableListOf<String>()
    var i = 0
    while (i < text.length) {
        when (val c = text[i]) {
            ' ', '\t', '\n', '\r' -> i++
            '(', ')' -> { tokens.add(c.toString()); i++ }
            else -> {
                val j = text.indexOfFirst(i) { it in " \t\n\r()" }
                tokens.add(text.substring(i, j))
                i = j
            }
        }
    }
    return tokens
}

private fun String.indexOfFirst(from: Int, pred: (Char) -> Boolean): Int {
    for (i in from until length) if (pred(this[i])) return i
    return length
}

//recursively builds a tree
private fun parseTokens(tokens: List<String>, pos: Int): Pair<Sexp, Int> {
    if (pos >= tokens.size) throw SchemeException("Unexpected end of input")

    val token = tokens[pos]
    if (token == ")") throw SchemeException("Unexpected ')' at position $pos")

    if (token == "(") {
        var cur = pos + 1
        if (cur >= tokens.size) throw SchemeException("Unclosed '(' — unexpected end of input")
        if (tokens[cur] == ")") throw SchemeException("Empty list '()' is not valid")

        val items = mutableListOf<Sexp>()
        while (true) {
            if (cur >= tokens.size) throw SchemeException("Unclosed '(' — missing ')'")
            if (tokens[cur] == ")") break
            val (item, next) = parseTokens(tokens, cur)
            items.add(item)
            cur = next
        }
        return Sexp.SList(items) to cur + 1
    }

    return Sexp.Atom(token) to pos + 1
}

//parses a string into a sexp
fun parseSexp(text: String): Sexp {
    val tokens = tokenize(text)
    if (tokens.isEmpty()) throw SchemeException("Input is empty")
    val (expr, remaining) = parseTokens(tokens, 0)
    if (remaining < tokens.size) throw SchemeException(
        "Unexpected token '${tokens[remaining]}' "
    )

    return expr
}
