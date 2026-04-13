fun main() {
    val example = """
        (define (f x)
          (if x
              (f 1 (f 4))
              (if x
                  (f 1)
                  4)))
    """
    println("Tail-recursive self-calls: ${analyze(example)}")
}
