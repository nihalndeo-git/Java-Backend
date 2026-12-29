"""L184: dot products, cosine similarity and matrix multiplication by hand. Run: ./run.sh 184"""
import math


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    def dot(a, b):
        if len(a) != len(b):
            raise ValueError("length mismatch")
        return sum(x * y for x, y in zip(a, b))

    def cosine(a, b):
        return dot(a, b) / math.sqrt(dot(a, a) * dot(b, b))

    def matmul(a, b):
        return [[dot(row, col) for col in zip(*b)] for row in a]

    check(dot([1, 2, 3], [4, 5, 6]) == 32, "1*4 + 2*5 + 3*6")
    check(math.isclose(cosine([1, 1], [10, 10]), 1.0), "same direction, whatever the length")
    check(cosine([1, 0], [0, 1]) == 0, "orthogonal")
    check(dot([1, 1], [10, 10]) > dot([1, 1], [1, 1]), "a raw dot product favours long vectors")

    A, B = [[1, 2], [3, 4]], [[0, 1], [1, 0]]
    check(matmul(A, B) != matmul(B, A), "order matters")
    check(matmul(matmul(A, B), [[1], [1]]) == matmul(A, matmul(B, [[1], [1]])), "grouping does not")
    check(matmul(A, matmul(B, [[5], [6]])) == matmul(matmul(A, B), [[5], [6]]), "two linear layers are one layer")
    print("All checks passed.")


if __name__ == "__main__":
    main()
