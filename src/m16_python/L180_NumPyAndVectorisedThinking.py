"""L180: broadcasting and matrix-vector product built from plain lists. Run: ./run.sh 180"""


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    def shape(a):
        return (len(a),) + shape(a[0]) if isinstance(a, list) else ()

    def broadcast_shape(x, y):
        size = max(len(x), len(y))
        x, y = (1,) * (size - len(x)) + x, (1,) * (size - len(y)) + y
        out = []
        for a, b in zip(x, y):
            if a != b and 1 not in (a, b):
                raise ValueError("shapes do not fit")
            out.append(max(a, b))
        return tuple(out)

    def matvec(matrix, vector):
        return [sum(m * v for m, v in zip(row, vector)) for row in matrix]

    check(shape([[1, 2, 3], [4, 5, 6]]) == (2, 3), "shape is rows then columns")
    check(broadcast_shape((2, 2), (2,)) == (2, 2), "a row is applied to every row")
    check(broadcast_shape((3, 1), (4,)) == (3, 4), "two stretches give a table")
    check(broadcast_shape((3, 1), (3,)) == (3, 3), "the classic surprise: 3 by 3, not 3")
    try:
        broadcast_shape((3,), (4,))
        fits = True
    except ValueError:
        fits = False
    check(not fits, "3 and 4 cannot be combined")

    docs = [[1.0, 0.0], [0.6, 0.8], [0.0, 1.0]]
    scores = matvec(docs, [1.0, 0.0])
    check(sorted(range(3), key=lambda i: -scores[i]) == [0, 1, 2], "documents ranked by similarity")
    print("All checks passed.")


if __name__ == "__main__":
    main()
