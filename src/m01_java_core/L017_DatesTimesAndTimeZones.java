import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/** L017: instants, local times, zones, daylight saving and testable clocks. Run: ./run.sh 17 */
public class L017_DatesTimesAndTimeZones {

    static boolean isExpired(Instant expiresAt, Clock clock) {
        return !clock.instant().isBefore(expiresAt);
    }

    public static void main(String[] args) {
        ZoneId india = ZoneId.of("Asia/Kolkata");
        ZoneId newYork = ZoneId.of("America/New_York");

        System.out.println("-- One moment, many wall clocks --");
        Instant moment = Instant.parse("2026-03-15T12:00:00Z");
        ZonedDateTime inIndia = moment.atZone(india);
        ZonedDateTime inNewYork = moment.atZone(newYork);
        System.out.println(inIndia + "\n" + inNewYork);
        check(inIndia.getHour() == 17 && inIndia.getMinute() == 30, "India is +05:30");
        check(inIndia.toInstant().equals(inNewYork.toInstant()), "they are the same instant");

        System.out.println("\n-- A local time is not a moment --");
        LocalDateTime nineAm = LocalDateTime.of(2026, 6, 1, 9, 0);
        check(!nineAm.atZone(india).toInstant().equals(nineAm.atZone(newYork).toInstant()),
                "9:00 means different instants in different places");

        System.out.println("\n-- Daylight saving (New York, 2026) --");
        ZonedDateTime gap = LocalDateTime.of(2026, 3, 8, 2, 30).atZone(newYork);
        System.out.println("02:30 on 8 March becomes " + gap.toLocalTime());
        check(gap.getHour() == 3, "that time never happened; Java moves it forward");
        ZonedDateTime first = LocalDateTime.of(2026, 11, 1, 1, 30).atZone(newYork);
        ZonedDateTime second = first.withLaterOffsetAtOverlap();
        check(Duration.between(first, second).toHours() == 1, "01:30 happens twice on 1 November");

        ZonedDateTime before = LocalDateTime.of(2026, 3, 7, 12, 0).atZone(newYork);
        long hoursPlusDay = Duration.between(before, before.plusDays(1)).toHours();
        System.out.println("plusDays(1) over the change lasted " + hoursPlusDay + " hours");
        check(hoursPlusDay == 23, "same wall time next day, only 23 hours later");
        check(before.plus(Duration.ofDays(1)).getHour() == 13, "24 exact hours lands at 13:00");

        System.out.println("\n-- Period and Duration --");
        LocalDate start = LocalDate.of(2026, 1, 31);
        check(start.plusMonths(1).equals(LocalDate.of(2026, 2, 28)), "month ends are clamped");
        check(start.plusMonths(1).plusMonths(1).equals(LocalDate.of(2026, 3, 28)), "and the 31st is lost");
        check(start.plusMonths(2).equals(LocalDate.of(2026, 3, 31)), "add from the original date instead");
        check(Period.between(start, LocalDate.of(2026, 3, 1)).getMonths() == 1, "Period counts calendar units");
        check(ChronoUnit.DAYS.between(start, LocalDate.of(2026, 3, 1)) == 29, "DAYS counts days");

        System.out.println("\n-- Formatting and testing --");
        String text = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm").format(inIndia);
        check(text.equals("15-03-2026 17:30"), "a formatter is immutable and thread-safe");
        Instant expiry = Instant.parse("2026-01-01T00:00:00Z");
        Clock justBefore = Clock.fixed(expiry.minusSeconds(1), ZoneOffset.UTC);
        Clock exactly = Clock.fixed(expiry, ZoneOffset.UTC);
        check(!isExpired(expiry, justBefore) && isExpired(expiry, exactly), "a fixed Clock tests the boundary");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
