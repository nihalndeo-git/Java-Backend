"""L192: a tiny automatic differentiation engine, checked against numerical gradients. Run: ./run.sh 192"""
import math


def check(condition, claim):
    if not condition:
        raise AssertionError("FAILED: " + claim)
    print("  ok:", claim)


def main():
    class Value:
        def __init__(self, data, parents=()):
            self.data, self.grad, self.parents = data, 0.0, parents

        def __add__(self, other):
            return Value(self.data + other.data, ((self, 1.0), (other, 1.0)))

        def __mul__(self, other):
            return Value(self.data * other.data, ((self, other.data), (other, self.data)))

        def tanh(self):
            out = math.tanh(self.data)
            return Value(out, ((self, 1 - out * out),))

        def backward(self):
            order, seen = [], set()

            def visit(v):
                if id(v) not in seen:
                    seen.add(id(v))
                    for parent, _ in v.parents:
                        visit(parent)
                    order.append(v)

            visit(self)
            self.grad = 1.0
            for v in reversed(order):
                for parent, local in v.parents:
                    parent.grad += local * v.grad

    def f(a, b, c):
        return (a * b + c).tanh() * a

    inputs = [0.5, -1.5, 0.8]
    a, b, c = (Value(v) for v in inputs)
    f(a, b, c).backward()

    def numeric(i, h=1e-6):
        up, down = inputs[:], inputs[:]
        up[i] += h
        down[i] -= h
        return (f(*map(Value, up)).data - f(*map(Value, down)).data) / (2 * h)

    for i, v in enumerate((a, b, c)):
        check(abs(v.grad - numeric(i)) < 1e-6, "gradient %d matches the numerical estimate" % i)

    x = Value(3.0)
    (x * x).backward()
    check(x.grad == 6.0, "a value used twice receives both contributions")
    check(0.25 ** 10 < 1e-5, "ten sigmoid layers can shrink a gradient a hundred thousand times")
    print("All checks passed.")


if __name__ == "__main__":
    main()
