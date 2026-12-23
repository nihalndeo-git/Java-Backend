import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;

/** L060: a lift as a state machine, and the choice between several lifts. Run: ./run.sh 60 */
public class L060_LLDElevator {

    enum Direction {
        UP(1), DOWN(-1), IDLE(0);

        final int delta;

        Direction(int delta) {
            this.delta = delta;
        }

        Direction opposite() {
            return this == UP ? DOWN : this == DOWN ? UP : IDLE;
        }
    }

    // ---------- One lift, LOOK algorithm: go on in one direction as long as something is there ----------
    static final class Elevator {
        final int id;
        int floor;
        Direction direction = Direction.IDLE;
        int travelled;
        private final TreeSet<Integer> stops = new TreeSet<>();     // buttons inside
        private final TreeSet<Integer> upCalls = new TreeSet<>();   // buttons on the floors
        private final TreeSet<Integer> downCalls = new TreeSet<>();

        Elevator(int id, int floor) {
            this.id = id;
            this.floor = floor;
        }

        void pressInside(int target) {
            if (target != floor) {
                stops.add(target);
            }
        }

        void call(int at, Direction wanted) {
            (wanted == Direction.UP ? upCalls : downCalls).add(at);
        }

        boolean hasWork() {
            return !stops.isEmpty() || !upCalls.isEmpty() || !downCalls.isEmpty();
        }

        /** One unit of time: open the doors here, or move one floor. @return true if the doors opened. */
        boolean step() {
            if (!hasWork()) {
                direction = Direction.IDLE;
                return false;
            }
            if (direction == Direction.IDLE) {
                direction = nearestIsAboveOrHere() ? Direction.UP : Direction.DOWN;
            }
            if (!anythingBeyond(direction) && !calls(direction).contains(floor)) {
                direction = direction.opposite(); // nothing left on this side
            }
            boolean open = stops.remove(floor) | calls(direction).remove(floor); // | : both must run
            if (!open) {
                floor += direction.delta;
                travelled++;
            }
            return open;
        }

        private TreeSet<Integer> calls(Direction d) {
            return d == Direction.UP ? upCalls : downCalls;
        }

        private boolean anythingBeyond(Direction d) {
            for (TreeSet<Integer> set : List.of(stops, upCalls, downCalls)) {
                if ((d == Direction.UP ? set.higher(floor) : set.lower(floor)) != null) {
                    return true;
                }
            }
            return false;
        }

        private boolean nearestIsAboveOrHere() {
            int up = Integer.MAX_VALUE;
            int down = Integer.MAX_VALUE;
            for (TreeSet<Integer> set : List.of(stops, upCalls, downCalls)) {
                Integer above = set.ceiling(floor);
                Integer below = set.lower(floor);
                up = above == null ? up : Math.min(up, above - floor);
                down = below == null ? down : Math.min(down, floor - below);
            }
            return up <= down;
        }

        /** Floors to travel until this call can be served (an estimate, ignoring door times). */
        int distanceTo(int at, Direction wanted) {
            if (direction == Direction.IDLE) {
                return Math.abs(at - floor);
            }
            boolean ahead = direction == Direction.UP ? at >= floor : at <= floor;
            if (ahead && wanted == direction) {
                return Math.abs(at - floor); // on the way
            }
            int turn = turningPoint();
            if (wanted != direction) {
                int t = direction == Direction.UP ? Math.max(turn, at) : Math.min(turn, at);
                return Math.abs(t - floor) + Math.abs(t - at); // to the end, then back
            }
            int bottom = farthest(direction.opposite(), at);
            return Math.abs(turn - floor) + Math.abs(turn - bottom) + Math.abs(at - bottom); // passed it: a whole round
        }

        private int turningPoint() {
            return farthest(direction, floor);
        }

        private int farthest(Direction d, int start) {
            int f = start;
            for (TreeSet<Integer> set : List.of(stops, upCalls, downCalls)) {
                if (!set.isEmpty()) {
                    f = d == Direction.UP ? Math.max(f, set.last()) : Math.min(f, set.first());
                }
            }
            return f;
        }
    }

    // ---------- Several lifts: choosing one is a strategy ----------
    interface Dispatcher {
        Elevator choose(List<Elevator> lifts, int at, Direction wanted);
    }

    static final Dispatcher NEAREST_USEFUL = (lifts, at, wanted) -> lifts.stream()
            .min(Comparator.<Elevator>comparingInt(e -> e.distanceTo(at, wanted)).thenComparingInt(e -> e.id)).orElseThrow();

    // ---------- Simulation with people ----------
    record Person(int arrives, int from, int to) {
        Direction wants() {
            return to > from ? Direction.UP : Direction.DOWN;
        }
    }

    record Result(double averageTime, int floorsTravelled) {}

    static Result simulateLook(List<Person> people) {
        var lift = new Elevator(1, 0);
        var waiting = new ArrayList<Person>();
        var riding = new ArrayList<Person>();
        var future = new ArrayList<>(people);
        long total = 0;
        int done = 0;
        for (int time = 0; done < people.size(); time++) {
            if (time > 100_000) {
                throw new IllegalStateException("somebody is never served");
            }
            for (var it = future.iterator(); it.hasNext(); ) {
                Person p = it.next();
                if (p.arrives() <= time) {
                    it.remove();
                    waiting.add(p);
                    lift.call(p.from(), p.wants());
                }
            }
            if (lift.step()) {
                for (var it = riding.iterator(); it.hasNext(); ) {
                    Person p = it.next();
                    if (p.to() == lift.floor) {
                        it.remove();
                        total += time - p.arrives();
                        done++;
                    }
                }
                for (var it = waiting.iterator(); it.hasNext(); ) {
                    Person p = it.next();
                    if (p.from() == lift.floor && p.wants() == lift.direction) {
                        it.remove();
                        riding.add(p);
                        lift.pressInside(p.to());
                    }
                }
            }
        }
        return new Result((double) total / people.size(), lift.travelled);
    }

    /** First come, first served: fetch one person, bring them, then the next. */
    static Result simulateFifo(List<Person> people) {
        int time = 0;
        int floor = 0;
        int travelled = 0;
        long total = 0;
        for (Person p : people) {
            time = Math.max(time, p.arrives());
            int way = Math.abs(p.from() - floor) + Math.abs(p.to() - p.from());
            time += way + 2; // two door openings
            travelled += way;
            floor = p.to();
            total += time - p.arrives();
        }
        return new Result((double) total / people.size(), travelled);
    }

    /** Somebody waits on floor 20 while floors 1 and 2 keep calling. @return time until served, or -1. */
    static int waitOnTop(boolean nearestFirst) {
        var lift = new Elevator(1, 1);
        var open = new TreeSet<>(List.of(20));
        lift.call(20, Direction.DOWN);
        for (int time = 0; time < 1_000; time++) {
            int busyFloor = 1 + time % 2;
            if (nearestFirst) {
                open.add(busyFloor);
                int here = lift.floor;
                int next = open.stream().min(Comparator.comparingInt(f -> Math.abs(f - here))).orElseThrow();
                if (next == here) {
                    open.remove(here);
                } else {
                    lift.floor += Integer.signum(next - here);
                }
            } else {
                lift.call(busyFloor, Direction.UP);
                lift.step();
            }
            if (lift.floor == 20) {
                return time;
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        System.out.println("-- One lift --");
        var lift = new Elevator(1, 5);
        lift.pressInside(8);
        lift.step(); // starts moving up
        lift.call(7, Direction.UP);
        lift.call(7, Direction.DOWN);
        lift.call(2, Direction.UP);
        var opened = new ArrayList<String>();
        while (lift.hasWork()) {
            if (lift.step()) {
                opened.add(lift.floor + " " + lift.direction);
            }
        }
        check(opened.equals(List.of("7 UP", "8 DOWN", "7 DOWN", "2 UP")), "order of stops: " + opened);
        lift.step();
        check(lift.direction == Direction.IDLE, "no work: idle");

        System.out.println("\n-- 200 people, 20 floors --");
        var random = new Random(60);
        var people = new ArrayList<Person>();
        int t = 0;
        for (int i = 0; i < 200; i++) {
            int from = random.nextInt(20);
            int to = (from + 1 + random.nextInt(19)) % 20;
            people.add(new Person(t += random.nextInt(6), from, to));
        }
        Result fifo = simulateFifo(people);
        Result look = simulateLook(people);
        System.out.printf("  first come first served: %.0f time units on average, %d floors%n", fifo.averageTime(), fifo.floorsTravelled());
        System.out.printf("  LOOK:                    %.0f time units on average, %d floors%n", look.averageTime(), look.floorsTravelled());
        check(look.averageTime() * 5 < fifo.averageTime(), "LOOK is more than five times faster");
        check(look.floorsTravelled() < fifo.floorsTravelled(), "and travels less");

        System.out.println("\n-- Starvation --");
        check(waitOnTop(true) == -1, "nearest first: the person on floor 20 is never fetched");
        check(waitOnTop(false) > 0 && waitOnTop(false) < 60, "LOOK: fetched after " + waitOnTop(false) + " steps");

        System.out.println("\n-- Three lifts --");
        var a = new Elevator(1, 3); // going up to 10
        a.pressInside(10);
        a.step();
        var b = new Elevator(2, 9); // going down to 0
        b.pressInside(0);
        b.step();
        var c = new Elevator(3, 0); // idle on the ground floor
        var all = List.of(a, b, c);
        check(NEAREST_USEFUL.choose(all, 6, Direction.UP) == a, "floor 6 up: lift 1 comes by anyway");
        check(NEAREST_USEFUL.choose(all, 6, Direction.DOWN) == b, "floor 6 down: lift 2 comes by anyway");
        check(NEAREST_USEFUL.choose(all, 1, Direction.UP) == c, "floor 1 up: lift 1 is past, the idle one goes");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
