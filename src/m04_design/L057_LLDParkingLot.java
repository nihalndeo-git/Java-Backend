import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/** L057: parking lot: entities, two strategies, and two cars racing for the last spot. Run: ./run.sh 57 */
public class L057_LLDParkingLot {

    enum Size { SMALL, MEDIUM, LARGE }

    enum VehicleType {
        MOTORBIKE(Size.SMALL), CAR(Size.MEDIUM), TRUCK(Size.LARGE);

        final Size needs;

        VehicleType(Size needs) {
            this.needs = needs;
        }
    }

    record Vehicle(String plate, VehicleType type) {}

    record Spot(int floor, int number, Size size) {}

    record Ticket(long id, Vehicle vehicle, Spot spot, Instant enteredAt) {}

    record Receipt(Ticket ticket, Duration parked, int cents) {}

    // ---------- What may change is an interface (strategy, lesson 49) ----------
    interface SpotPolicy {
        /** The order in which free spots of one size are offered. */
        Comparator<Spot> order();
    }

    interface Pricing {
        int cents(VehicleType type, Duration parked);
    }

    static final class NearestFirst implements SpotPolicy {
        public Comparator<Spot> order() {
            return Comparator.comparingInt(Spot::floor).thenComparingInt(Spot::number);
        }
    }

    record HourlyPricing(Map<VehicleType, Integer> centsPerHour, Duration freeTime, int dayMaximum) implements Pricing {
        public int cents(VehicleType type, Duration parked) {
            if (parked.compareTo(freeTime) <= 0) {
                return 0;
            }
            long days = parked.toDays();
            Duration rest = parked.minusDays(days);
            long startedHours = (rest.toMinutes() + 59) / 60; // every started hour counts
            long lastDay = Math.min(dayMaximum, startedHours * centsPerHour.get(type));
            return Math.toIntExact(days * dayMaximum + lastDay);
        }
    }

    static final class LotFull extends RuntimeException {}

    static final class ParkingLot {
        private final Map<Size, ConcurrentSkipListSet<Spot>> free = new EnumMap<>(Size.class);
        private final Map<Long, Ticket> active = new ConcurrentHashMap<>();
        private final Set<String> inside = ConcurrentHashMap.newKeySet();
        private final AtomicLong nextId = new AtomicLong(1);
        private final Pricing pricing;
        private final Clock clock;

        ParkingLot(List<Spot> spots, SpotPolicy policy, Pricing pricing, Clock clock) {
            for (Size s : Size.values()) {
                free.put(s, new ConcurrentSkipListSet<>(policy.order()));
            }
            spots.forEach(s -> free.get(s.size()).add(s));
            this.pricing = pricing;
            this.clock = clock;
        }

        Ticket enter(Vehicle v) {
            if (!inside.add(v.plate())) {
                throw new IllegalStateException(v.plate() + " is already inside");
            }
            Spot spot = takeSpot(v.type().needs).orElseThrow(() -> {
                inside.remove(v.plate()); // undo, otherwise this car could never come again
                return new LotFull();
            });
            var ticket = new Ticket(nextId.getAndIncrement(), v, spot, clock.instant());
            active.put(ticket.id(), ticket);
            return ticket;
        }

        /** The smallest size that fits first; pollFirst() removes atomically: nobody else gets the same spot. */
        private Optional<Spot> takeSpot(Size needed) {
            for (Size s : Size.values()) {
                if (s.compareTo(needed) >= 0) {
                    Spot spot = free.get(s).pollFirst();
                    if (spot != null) {
                        return Optional.of(spot);
                    }
                }
            }
            return Optional.empty();
        }

        Receipt leave(long ticketId) {
            Ticket t = active.remove(ticketId); // atomic: the second attempt with the same ticket gets null
            if (t == null) {
                throw new IllegalArgumentException("unknown or used ticket " + ticketId);
            }
            Duration parked = Duration.between(t.enteredAt(), clock.instant());
            int cents;
            try {
                cents = pricing.cents(t.vehicle().type(), parked);
            } catch (RuntimeException e) {
                active.put(ticketId, t); // nothing was paid: the ticket stays valid, the spot stays taken
                throw e;
            }
            inside.remove(t.vehicle().plate());
            free.get(t.spot().size()).add(t.spot());
            return new Receipt(t, parked, cents);
        }

        int freeSpots(Size s) {
            return free.get(s).size();
        }
    }

    /** The racing version: look first, take later. */
    static final class RacyLot {
        final boolean[] taken = new boolean[1];
        final AtomicInteger parked = new AtomicInteger();

        void enter(CountDownLatch bothLooked) throws InterruptedException {
            if (!taken[0]) {
                bothLooked.countDown();
                bothLooked.await(); // makes the unlucky timing certain
                taken[0] = true;
                parked.incrementAndGet();
            }
        }
    }

    static final class TestClock extends Clock {
        Instant now = Instant.parse("2026-01-01T08:00:00Z");

        void advance(Duration d) {
            now = now.plus(d);
        }

        public Instant instant() {
            return now;
        }

        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }
    }

    static boolean throwsA(Class<? extends Exception> type, Runnable r) {
        try {
            r.run();
            return false;
        } catch (RuntimeException e) {
            return type.isInstance(e);
        }
    }

    public static void main(String[] args) throws Exception {
        var clock = new TestClock();
        var pricing = new HourlyPricing(Map.of(VehicleType.MOTORBIKE, 100, VehicleType.CAR, 200, VehicleType.TRUCK, 500),
                Duration.ofMinutes(10), 1_500);
        var spots = List.of(new Spot(1, 1, Size.SMALL), new Spot(2, 1, Size.MEDIUM), new Spot(1, 2, Size.MEDIUM), new Spot(1, 3, Size.LARGE));
        var lot = new ParkingLot(spots, new NearestFirst(), pricing, clock);

        System.out.println("-- Choosing a spot --");
        var car1 = lot.enter(new Vehicle("CAR-1", VehicleType.CAR));
        check(car1.spot().equals(new Spot(1, 2, Size.MEDIUM)), "nearest medium spot: floor 1");
        lot.enter(new Vehicle("CAR-2", VehicleType.CAR));
        var car3 = lot.enter(new Vehicle("CAR-3", VehicleType.CAR));
        check(car3.spot().size() == Size.LARGE, "medium is full: a car may use a large spot");
        check(throwsA(LotFull.class, () -> lot.enter(new Vehicle("TRUCK", VehicleType.TRUCK))), "no room for the truck");
        check(lot.freeSpots(Size.SMALL) == 1, "the small spot stays free: a truck does not fit there");

        System.out.println("\n-- Leaving and paying --");
        clock.advance(Duration.ofMinutes(61));
        Receipt r = lot.leave(car1.id());
        check(r.cents() == 400, "61 minutes = 2 started hours = 4.00");
        check(throwsA(IllegalArgumentException.class, () -> lot.leave(car1.id())), "the ticket works only once");
        check(throwsA(IllegalStateException.class, () -> lot.enter(new Vehicle("CAR-3", VehicleType.CAR))), "the same plate cannot be inside twice");
        lot.leave(car3.id());
        check(lot.enter(new Vehicle("TRUCK", VehicleType.TRUCK)).spot().size() == Size.LARGE, "refused before, may come in now");

        System.out.println("\n-- Prices at the borders --");
        check(pricing.cents(VehicleType.CAR, Duration.ofMinutes(10)) == 0, "10 minutes: free");
        check(pricing.cents(VehicleType.CAR, Duration.ofMinutes(11)) == 200, "11 minutes: one hour");
        check(pricing.cents(VehicleType.CAR, Duration.ofMinutes(60)) == 200, "exactly 60 minutes: still one hour");
        check(pricing.cents(VehicleType.CAR, Duration.ofHours(20)) == 1_500, "20 hours: day maximum");
        check(pricing.cents(VehicleType.CAR, Duration.ofHours(25)) == 1_700, "25 hours: maximum + 1 hour");

        System.out.println("\n-- The price computation fails once --");
        var broken = new boolean[] {true};
        var one = new ParkingLot(List.of(new Spot(1, 1, Size.MEDIUM)), new NearestFirst(), (type, parked) -> {
            if (broken[0]) {
                throw new IllegalStateException("no price list");
            }
            return 100;
        }, clock);
        var ticket = one.enter(new Vehicle("CAR-9", VehicleType.CAR));
        check(throwsA(IllegalStateException.class, () -> one.leave(ticket.id())) && one.freeSpots(Size.MEDIUM) == 0, "the car is still inside");
        broken[0] = false;
        check(one.leave(ticket.id()).cents() == 100 && one.freeSpots(Size.MEDIUM) == 1, "the same ticket works at the second attempt");

        System.out.println("\n-- The race for the last spot --");
        var racy = new RacyLot();
        var looked = new CountDownLatch(2);
        try (var pool = Executors.newFixedThreadPool(2)) {
            for (int i = 0; i < 2; i++) {
                pool.submit(() -> {
                    racy.enter(looked);
                    return null;
                });
            }
        }
        check(racy.parked.get() == 2, "look first, take later: two cars on one spot");

        var manySpots = java.util.stream.IntStream.range(0, 50).mapToObj(i -> new Spot(1, i, Size.MEDIUM)).toList();
        var busy = new ParkingLot(manySpots, new NearestFirst(), pricing, clock);
        Set<Spot> given = ConcurrentHashMap.newKeySet();
        var in = new AtomicInteger();
        var refused = new AtomicInteger();
        try (var pool = Executors.newFixedThreadPool(16)) {
            for (int i = 0; i < 500; i++) {
                String plate = "P" + i;
                pool.submit(() -> {
                    try {
                        given.add(busy.enter(new Vehicle(plate, VehicleType.CAR)).spot());
                        in.incrementAndGet();
                    } catch (LotFull e) {
                        refused.incrementAndGet();
                    }
                });
            }
        }
        check(in.get() == 50 && refused.get() == 450 && given.equals(new HashSet<>(manySpots)), "500 cars, 50 spots, 16 gates: every spot given exactly once");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
