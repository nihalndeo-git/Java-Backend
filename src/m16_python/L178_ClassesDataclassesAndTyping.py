"""L178: dataclass equality and immutability, and hints that are not enforced. Run: ./run.sh 178"""
import dataclasses


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    @dataclasses.dataclass(frozen=True)
    class Money:
        amount: int
        currency: str = "INR"

    @dataclasses.dataclass
    class Cart:
        items: list = dataclasses.field(default_factory=list)

        def __len__(self):
            return len(self.items)

    check(Money(5) == Money(5), "equality by value")
    check(len({Money(5), Money(5)}) == 1, "a frozen dataclass can be hashed")
    try:
        Money(5).amount = 6
        frozen = False
    except dataclasses.FrozenInstanceError:
        frozen = True
    check(frozen, "and cannot be changed")

    a, b = Cart(), Cart()
    a.items.append("pen")
    check(len(a) == 1 and len(b) == 0, "each cart has its own list")

    class Shared:
        items = []

    Shared().items.append("oops")
    check(Shared().items == ["oops"], "a class attribute is shared by all instances")

    def double(n: int) -> int:
        return n * 2

    check(double("ab") == "abab", "the hint did not stop a string")
    print("All checks passed.")


if __name__ == "__main__":
    main()
