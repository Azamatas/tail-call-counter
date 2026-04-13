fun countTailCalls(expr: Sexp, fnName: String, isTail: Boolean): Int = when (expr) {
    // never a call if atom
    is Sexp.Atom -> 0

    is Sexp.SList -> {
        val head = expr.items[0]
        val rest = expr.items.drop(1)

        if (head == Sexp.Atom("if")) {
            if (rest.size != 3) throw SchemeException(
                "if requires exactly 3 arguments (cond then else), got ${rest.size}"
            )
            val (cond, then, elseBranch) = rest
            countTailCalls(cond, fnName, false) +
            countTailCalls(then, fnName, isTail) +
            countTailCalls(elseBranch, fnName, isTail)
        } else {
            val selfCall = if (head == Sexp.Atom(fnName) && isTail) 1 else 0
            val argCounts = rest.sumOf { countTailCalls(it, fnName, false) }
            selfCall + argCounts
        }
    }
}

fun analyze(schemeCode: String): Int {
    val form = parseSexp(schemeCode) as? Sexp.SList
        ?: throw SchemeException("Top-level form must be a list, got an atom")

    if (form.items.size != 3)
        throw SchemeException("define requires exactly 3 parts: define (name parameters) and body"
    )
    if (form.items[0] != Sexp.Atom("define"))
        throw SchemeException("Top level must start with define, got '${form.items[0]}'"
    )

    val signature = form.items[1] as? Sexp.SList
        ?: throw SchemeException("define's second element must be name, params,but it is atom")
    if (signature.items.isEmpty())
        throw SchemeException( "define signature is empty (expected name and params)"
    )

    val fnName = (signature.items[0] as? Sexp.Atom)?.value
        ?: throw SchemeException("Function name must be atom but got a list")

    val body = form.items[2]
    return countTailCalls(body, fnName, isTail = true)
}
