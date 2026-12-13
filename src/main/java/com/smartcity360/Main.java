package com.smartcity360;

import com.smartcity360.chain.CityManagerHandler;
import com.smartcity360.chain.Complaint;
import com.smartcity360.chain.ComplaintHandler;
import com.smartcity360.chain.LocalStaffHandler;
import com.smartcity360.chain.Severity;
import com.smartcity360.chain.SupervisorHandler;
import com.smartcity360.composite.Building;
import com.smartcity360.composite.CityComponent;
import com.smartcity360.composite.CityZone;
import com.smartcity360.composite.ZoneLevel;
import com.smartcity360.decorator.AuthenticationDecorator;
import com.smartcity360.decorator.CompressionDecorator;
import com.smartcity360.decorator.DataStream;
import com.smartcity360.decorator.EncryptionDecorator;
import com.smartcity360.decorator.EnergyMeterStream;
import com.smartcity360.flyweight.MemoryBenchmark;
import com.smartcity360.flyweight.StreetLight;
import com.smartcity360.flyweight.StreetLightFactory;
import com.smartcity360.flyweight.StreetLightType;
import com.smartcity360.interpreter.CityPolicy;
import com.smartcity360.interpreter.Context;
import com.smartcity360.interpreter.PolicyParseException;

import java.util.Set;

/**
 * SmartCity360 demo: runs one scenario per design pattern (Parts A-E) and
 * finishes with a short integrated scenario that uses all of them together.
 */
public class Main {

    private static final String TOKEN = "meter-token-77";
    private static final String SIGNING_SECRET = "city-signing-secret";
    private static final String PASSPHRASE = "city-encryption-passphrase";

    public static void main(String[] args) {
        System.out.println("##############################################");
        System.out.println("#   SmartCity360 - Object Oriented Design Patterns II   #");
        System.out.println("##############################################");

        partA_decorator();
        CityZone city = partB_composite();
        partC_chain();
        partD_flyweight();
        partE_interpreter();
        integratedScenario(city);
    }

    // ------------------------------------------------------------------
    // Part A - Decorator: layered security for energy-meter streams
    // ------------------------------------------------------------------
    private static void partA_decorator() {
        header("PART A - DECORATOR : Dynamic security wrappers for data streams");

        DataStream plain = new EnergyMeterStream("MTR-001");
        System.out.println("Plain stream      : " + plain.describe());
        System.out.println("  wire payload    : " + plain.transmit("kWh=42.7"));

        DataStream secure = secureStream("MTR-001");
        System.out.println("\nSecured stream    : " + secure.describe());
        String wire = secure.transmit("kWh=42.7");
        System.out.println("  wire payload    : " + shorten(wire));

        // Receiver reverses the layers in the opposite order.
        String signed = CompressionDecorator.decompress(EncryptionDecorator.decrypt(wire, PASSPHRASE));
        System.out.println("  receiver: signature valid = " + AuthenticationDecorator.verify(signed, SIGNING_SECRET));
        System.out.println("  receiver: original data   = " + AuthenticationDecorator.payloadOf(signed));

        // Layers are optional and re-orderable: a low-power sensor may skip compression.
        DataStream light = new AuthenticationDecorator(
                new EncryptionDecorator(new EnergyMeterStream("MTR-002"), PASSPHRASE),
                TOKEN, Set.of(TOKEN), SIGNING_SECRET);
        System.out.println("\nLightweight stream: " + light.describe());

        // Authentication layer blocks unauthorised senders before anything is sent.
        DataStream rogue = new AuthenticationDecorator(new EnergyMeterStream("MTR-999"),
                "stolen-token", Set.of(TOKEN), SIGNING_SECRET);
        try {
            rogue.transmit("kWh=1");
        } catch (SecurityException e) {
            System.out.println("Rogue stream blocked: " + e.getMessage());
        }
    }

    private static DataStream secureStream(String meterId) {
        // Outermost layer is applied first: authenticate/sign -> compress -> encrypt -> send
        return new AuthenticationDecorator(
                new CompressionDecorator(
                        new EncryptionDecorator(new EnergyMeterStream(meterId), PASSPHRASE)),
                TOKEN, Set.of(TOKEN), SIGNING_SECRET);
    }

    // ------------------------------------------------------------------
    // Part B - Composite: city -> district -> street -> building
    // ------------------------------------------------------------------
    private static CityZone partB_composite() {
        header("PART B - COMPOSITE : Hierarchical structure of smart zones");

        CityZone city = new CityZone("Metro City", ZoneLevel.CITY)
                .add(new CityZone("Central District", ZoneLevel.DISTRICT)
                        .add(new CityZone("Main Street", ZoneLevel.STREET)
                                .add(new Building("City Hall", 320.5))
                                .add(new Building("Library", 150.0)))
                        .add(new CityZone("Market Street", ZoneLevel.STREET)
                                .add(new Building("Central Market", 410.0))))
                .add(new CityZone("Harbour District", ZoneLevel.DISTRICT)
                        .add(new CityZone("Dock Road", ZoneLevel.STREET)
                                .add(new Building("Warehouse A", 520.0))
                                .add(new Building("Warehouse B", 495.5))));

        System.out.println("Initial city tree:");
        city.display("  ");
        System.out.printf("%nreportUsage() on whole city : %.1f kWh%n", city.reportUsage());

        CityComponent mainStreet = findByName(city, "Main Street");
        System.out.printf("reportUsage() on Main Street  : %.1f kWh (same call, different level)%n",
                mainStreet.reportUsage());

        System.out.println("\nshutdownPower() on Harbour District only...");
        findByName(city, "Harbour District").shutdownPower();
        city.display("  ");
        System.out.printf("%nCity usage after shutdown   : %.1f kWh%n", city.reportUsage());

        // Returned so the integrated scenario reuses it (Harbour District is still powered off).
        return city;
    }

    /** Depth-first search helper to show that any node is addressable uniformly. */
    private static CityComponent findByName(CityComponent root, String name) {
        if (root.getName().equals(name)) {
            return root;
        }
        if (root instanceof CityZone zone) {
            for (CityComponent child : zone.getChildren()) {
                CityComponent found = findByName(child, name);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // Part C - Chain of Responsibility: complaint escalation
    // ------------------------------------------------------------------
    private static void partC_chain() {
        header("PART C - CHAIN OF RESPONSIBILITY : Escalation of citizen complaints");

        ComplaintHandler chain = buildChain();

        Complaint[] complaints = {
                new Complaint(1, "A. Perera", "Garbage bin not collected", Severity.LOW),
                new Complaint(2, "K. Silva", "Streetlight out for a week", Severity.MEDIUM),
                new Complaint(3, "R. Fernando", "Burst water main flooding road", Severity.HIGH),
                new Complaint(4, "S. Nadarajah", "Gas smell near school", Severity.CRITICAL)
        };
        for (Complaint c : complaints) {
            chain.handle(c);
            printTrail(c);
        }

        // Drawback demo: a chain with no final authority can leave requests unhandled.
        System.out.println("Drawback demo - chain WITHOUT a City Manager:");
        ComplaintHandler shortChain = new LocalStaffHandler();
        shortChain.setNext(new SupervisorHandler());
        Complaint orphan = new Complaint(5, "T. Kumar", "Bridge crack reported", Severity.HIGH);
        boolean handled = shortChain.handle(orphan);
        printTrail(orphan);
        System.out.println("  handled = " + handled + "  (the sender never learns why - hence the audit trail)");
    }

    private static ComplaintHandler buildChain() {
        ComplaintHandler staff = new LocalStaffHandler();
        staff.setNext(new SupervisorHandler()).setNext(new CityManagerHandler());
        return staff;
    }

    private static void printTrail(Complaint c) {
        System.out.printf("Complaint #%d [%s] \"%s\"%n", c.getId(), c.getSeverity(), c.getDescription());
        c.getTrail().forEach(line -> System.out.println("    - " + line));
    }

    // ------------------------------------------------------------------
    // Part D - Flyweight: thousands of identical street lights
    // ------------------------------------------------------------------
    private static void partD_flyweight() {
        header("PART D - FLYWEIGHT : Efficient management of smart street lights");

        StreetLightFactory factory = new StreetLightFactory();
        StreetLightType standard = factory.getType("LumaStreet LED-X200", 90, 11000, 4000, "dim 50% 23:00-05:00");
        StreetLightType lowPower = factory.getType("LumaStreet LED-X100", 45, 5500, 3000, "dim 30% 22:00-05:30");

        StreetLight a = new StreetLight(1, 7.1000, 80.2000, standard);
        StreetLight b = new StreetLight(2, 7.1010, 80.2010, standard);
        StreetLight c = new StreetLight(3, 7.1020, 80.2020, lowPower);
        a.switchOn();
        c.switchOn();
        System.out.println(a.status());
        System.out.println(b.status());
        System.out.println(c.status());
        System.out.println("Lights #1 and #2 share the same flyweight object: " + (a.getType() == b.getType()));
        System.out.println("Distinct flyweights created so far: " + factory.typeCount());

        for (int n : new int[]{10_000, 50_000}) {
            MemoryBenchmark.Result r = MemoryBenchmark.compare(n);
            System.out.printf("%n%,d lights -> without Flyweight: %.2f MB | with Flyweight: %.2f MB | saving: %.0f%% | flyweights: %d%n",
                    r.count(), mb(r.unsharedBytes()), mb(r.sharedBytes()), r.savingPercent(), r.flyweights());
        }
        System.out.println("(measurements are approximate and vary with JVM/GC)");
    }

    private static double mb(long bytes) {
        return bytes / (1024.0 * 1024.0);
    }

    // ------------------------------------------------------------------
    // Part E - Interpreter: city policies written in a mini-language
    // ------------------------------------------------------------------
    private static void partE_interpreter() {
        header("PART E - INTERPRETER : City policies defined in a DSL");

        CityPolicy noise = noisePolicy();
        CityPolicy parking = new CityPolicy("Parking",
                "NOT (hour BETWEEN 0 AND 5) AND duration <= 120");

        System.out.println("Policy '" + noise.getName() + "': " + noise.getSource());
        System.out.println("  syntax tree: " + noise.syntaxTree());
        check(noise, new Context().set("noise", 50).set("hour", 23));
        check(noise, new Context().set("noise", 65).set("hour", 14));
        check(noise, new Context().set("noise", 65).set("hour", 23));

        System.out.println("\nPolicy '" + parking.getName() + "': " + parking.getSource());
        System.out.println("  syntax tree: " + parking.syntaxTree());
        check(parking, new Context().set("hour", 10).set("duration", 90));
        check(parking, new Context().set("hour", 3).set("duration", 30));
        check(parking, new Context().set("hour", 10).set("duration", 180));

        // Rules are DATA: change the text and behaviour changes with no recompilation.
        CityPolicy stricter = new CityPolicy("Noise (stricter)",
                "noise <= 45 OR (hour BETWEEN 7 AND 21 AND noise <= 60)");
        System.out.println("\nUpdated policy loaded at runtime: " + stricter.getSource());
        check(stricter, new Context().set("noise", 65).set("hour", 14));

        try {
            new CityPolicy("Broken", "noise <= AND hour");
        } catch (PolicyParseException e) {
            System.out.println("\nInvalid rule rejected at load time: " + e.getMessage());
        }
    }

    private static CityPolicy noisePolicy() {
        return new CityPolicy("Noise",
                "noise <= 55 OR (hour BETWEEN 7 AND 21 AND noise <= 70)");
    }

    private static void check(CityPolicy policy, Context ctx) {
        System.out.printf("  %-34s -> %s%n", ctx, policy.isSatisfiedBy(ctx) ? "COMPLIANT" : "VIOLATION");
    }

    // ------------------------------------------------------------------
    // Integrated scenario: all five patterns cooperating
    // ------------------------------------------------------------------
    private static void integratedScenario(CityZone city) {
        header("INTEGRATED SCENARIO - all five patterns working together");

        // Composite: gather usage from the whole city
        double usage = city.reportUsage();
        System.out.printf("1. [Composite]   city usage collected: %.1f kWh%n", usage);

        // Decorator: send the report over a secured stream
        DataStream channel = secureStream("CITY-GATEWAY");
        String wire = channel.transmit(String.format("city_usage_kwh=%.1f", usage));
        String signed = CompressionDecorator.decompress(EncryptionDecorator.decrypt(wire, PASSPHRASE));
        System.out.println("2. [Decorator]   report sent securely; receiver read: "
                + AuthenticationDecorator.payloadOf(signed)
                + " (signature valid = " + AuthenticationDecorator.verify(signed, SIGNING_SECRET) + ")");

        // Flyweight: street lights are dimmed at night
        StreetLightFactory factory = new StreetLightFactory();
        StreetLightType type = factory.getType("LumaStreet LED-X200", 90, 11000, 4000, "dim 50% 23:00-05:00");
        StreetLight light = new StreetLight(101, 7.1, 80.2, type);
        light.switchOn();
        System.out.println("3. [Flyweight]   " + light.status());

        // Interpreter: evaluate the noise policy against a sensor reading
        Context reading = new Context().set("noise", 78).set("hour", 23);
        CityPolicy policy = noisePolicy();
        boolean ok = policy.isSatisfiedBy(reading);
        System.out.println("4. [Interpreter] noise policy on " + reading + " -> " + (ok ? "COMPLIANT" : "VIOLATION"));

        // Chain: a violation becomes a complaint that escalates
        if (!ok) {
            Complaint auto = new Complaint(900, "Noise sensor #12", "Night-time noise limit exceeded", Severity.HIGH);
            boolean handled = buildChain().handle(auto);
            System.out.println("5. [Chain]       complaint auto-filed and handled = " + handled);
            auto.getTrail().forEach(line -> System.out.println("       - " + line));
        }
    }

    // ------------------------------------------------------------------
    private static void header(String title) {
        System.out.println("\n==============================================================");
        System.out.println(title);
        System.out.println("==============================================================");
    }

    private static String shorten(String s) {
        return s.length() <= 70 ? s : s.substring(0, 67) + "... (" + s.length() + " chars)";
    }
}
