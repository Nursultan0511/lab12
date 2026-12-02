package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] INITIALS = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, int e) {
        switch (e) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            default -> m.refill(2);
        }
    }

    static List<String> violated(GumballMachine m) {
        List<String> v = new ArrayList<>();
        if (!(m.getGumballs() >= 0)) v.add("I1");
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0)) v.add("I2");
        if (m.hasCoin() != (m.getState() == State.READY)) v.add("I3");
        return v;
    }

    @Test
    void boundedExploration_depth5_noInvariantViolation() {
        long total = 0, bad = 0;
        String shortest = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {      // гүнийг өсгөж хайна
            long combos = 1L << (2 * depth);                    // 4^depth
            for (int init : INITIALS) {
                for (long code = 0; code < combos; code++) {
                    int[] seq = new int[depth];
                    long c = code;
                    for (int i = depth - 1; i >= 0; i--) { seq[i] = (int) (c % 4); c /= 4; }

                    GumballMachine m = new GumballMachine(init);
                    for (int e : seq) apply(m, e);
                    total++;

                    List<String> v = violated(m);
                    if (!v.isEmpty()) {
                        bad++;
                        if (shortest == null) {
                            List<String> names = new ArrayList<>();
                            for (int e : seq) names.add(EVENTS[e]);
                            shortest = "эхний бохь=" + init + ", дараалал=" + names
                                     + ", зөрчигдсөн=" + v + ", гүн=" + depth;
                        }
                    }
                }
            }
        }

        System.out.println("=== Bounded checker ===");
        System.out.println("Шалгасан нийт дараалал: " + total
                + " (хоосон дараалал оруулсан; хоосонгүй: " + (total - 3) + ")");
        System.out.println("Зөрчилтэй дараалал: " + bad);
        System.out.println("Хамгийн богино сөрөг жишээ: " + (shortest == null ? "олдсонгүй" : shortest));

        assertEquals(0, bad, "Инвариант зөрчигдлөө. Хамгийн богино сөрөг жишээ: " + shortest);
    }
}
