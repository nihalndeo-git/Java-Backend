"""L175: the Python behaviours that surprise someone coming from Java. Run: ./run.sh 175"""


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    def add(item, bag=[]):
        bag.append(item)
        return bag

    def add_fixed(item, bag=None):
        bag = [] if bag is None else bag
        bag.append(item)
        return bag

    add(1)
    check(add(2) == [1, 2], "a mutable default is shared between calls")
    add_fixed(1)
    check(add_fixed(2) == [2], "None plus a new list is not")

    a = [1, 2]
    b = a
    b.append(3)
    check(a == [1, 2, 3] and a is b, "assignment copies the reference")
    c = list(a)
    check(c == a and c is not a, "equal value, different object")

    grid = [[0] * 2] * 3
    grid[0][0] = 1
    check(grid == [[1, 0]] * 3, "three names for one row")
    good = [[0] * 2 for _ in range(3)]
    good[0][0] = 1
    check(good == [[1, 0], [0, 0], [0, 0]], "a comprehension makes separate rows")

    check(not [] and not 0 and not "" and bool("False"), "empty is false, a non-empty string is true")
    check(7 // 2 == 3 and -7 // 2 == -4, "floor division rounds down, unlike Java's toward zero")
    print("All checks passed.")


if __name__ == "__main__":
    main()
