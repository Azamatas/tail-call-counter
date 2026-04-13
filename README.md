# Scheme Tail Call Counter

Reads a Scheme function definition and counts how many times it tail-recursively calls itself.

## Example

```scheme
(define (f x)
  (if x
      (f 1 (f 4))
      (if x
          (f 1)
          4)))
```

**Result:** 2 tail-recursive calls

## Run

```bash
./gradlew run
```

## Test

```bash
./gradlew test
```
