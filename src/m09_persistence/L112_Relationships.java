import java.util.*;

/** L112: the owning side decides what reaches the database. Run: ./run.sh 112 */
public class L112_Relationships {

    static final class Order {
        final List<Item> items = new ArrayList<>();

        void add(Item i) {
            items.add(i);
            i.order = this;
        }
    }

    static final class Item {
        Order order; // the owning side: only this becomes the foreign key
        final String name;

        Item(String name) {
            this.name = name;
        }
    }

    static Map<String, Boolean> save(List<Item> items) {
        Map<String, Boolean> hasForeignKey = new HashMap<>();
        items.forEach(i -> hasForeignKey.put(i.name, i.order != null));
        return hasForeignKey;
    }

    public static void main(String[] args) {
        Order order = new Order();
        Item forgotten = new Item("pen");
        order.items.add(forgotten);
        check(!save(List.of(forgotten)).get("pen"), "only the list was changed: order_id is null");
        Item good = new Item("ink");
        order.add(good);
        check(save(List.of(good)).get("ink"), "the helper sets the owning side too");

        Set<Item> orphans = new HashSet<>(List.of(good));
        order.items.remove(good);
        orphans.removeIf(order.items::contains);
        check(orphans.contains(good), "taken out of the collection: orphanRemoval would delete it");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
