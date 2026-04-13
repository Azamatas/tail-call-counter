import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import java.util.stream.Stream

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TailCallCounterTest {

    data class CountCase(val name: String, val code: String, val expected: Int)

    fun countCases(): Stream<CountCase> = Stream.of(
        CountCase(
            "Problem example",
            """
            (define (f x)
              (if x
                  (f 1 (f 4))
                  (if x
                      (f 1)
                      4)))
            """,
            2
        ),
        CountCase(
            "Direct tail self-call",
            "(define (g x) (g x))",
            1
        ),
        CountCase(
            "Outer tail, inner is arg",
            "(define (h x) (h (h x)))",
            1
        ),
        CountCase(
            "No self-calls",
            "(define (k x) (if x 1 2))",
            0
        ),
        CountCase(
            "Nested if, both branches tail",
            """
            (define (m x y)
              (if x
                  (if y
                      (m 1 2)
                      (m 3 4))
                  5))
            """,
            2
        ),
        CountCase(
            "Self-call only in condition — not tail",
            "(define (n x) (if (n x) 1 2))",
            0
        ),
        CountCase(
            "Self-call only as argument to another fn",
            "(define (p x) (q (p x)))",
            0
        ),
        CountCase(
            "No calls",
            "(define (c x) 42)",
            0
        ),
        CountCase(
            "Multiple tail calls across deeply nested ifs",
            """
            (define (d x)
              (if x
                  (if x
                      (if x
                          (d 1)
                          (d 2))
                      (d 3))
                  (d 4)))
            """,
            4
        ),
    )

    @ParameterizedTest(name = "{0}")
    @MethodSource("countCases")
    fun `counts tail calls correctly`(case: CountCase) {
        assertEquals(case.expected, analyze(case.code))
    }

    data class ErrorCase(val name: String, val code: String)

    fun errorCases(): Stream<ErrorCase> = Stream.of(
        ErrorCase("Empty input", ""),
        ErrorCase("Unexpected closing paren", ")"),
        ErrorCase("Unclosed paren", "(define (f x) (if x"),
        ErrorCase("Empty list", "(define (f x) ())"),
        ErrorCase("Not a define", "(if x 1 2)"),
        ErrorCase("Atom instead of define list", "hello"),
        ErrorCase("define with atom signature", "(define f body)"),
        ErrorCase("if with too few args", "(define (f x) (if x 1))"),
        ErrorCase("if with too many args", "(define (f x) (if x 1 2 3))"),
        ErrorCase("Extra token after expression", "(define (f x) x) extra"),
    )

    @ParameterizedTest(name = "{0}")
    @MethodSource("errorCases")
    fun `throws SchemeException on malformed input`(case: ErrorCase) {
        assertThrows(SchemeException::class.java) { analyze(case.code) }
    }
}
