sealed class Sexp {
    data class Atom(val value: String) : Sexp()
    data class SList(val items: List<Sexp>) : Sexp()
}

class SchemeException(message: String) : Exception(message)
