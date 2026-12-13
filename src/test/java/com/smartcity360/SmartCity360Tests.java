package com.smartcity360;

import com.smartcity360.chain.CityManagerHandler;
import com.smartcity360.chain.Complaint;
import com.smartcity360.chain.ComplaintHandler;
import com.smartcity360.chain.LocalStaffHandler;
import com.smartcity360.chain.Severity;
import com.smartcity360.chain.SupervisorHandler;
import com.smartcity360.composite.Building;
import com.smartcity360.composite.CityZone;
import com.smartcity360.composite.ZoneLevel;
import com.smartcity360.decorator.AuthenticationDecorator;
import com.smartcity360.decorator.CompressionDecorator;
import com.smartcity360.decorator.DataStream;
import com.smartcity360.decorator.EncryptionDecorator;
import com.smartcity360.decorator.EnergyMeterStream;
import com.smartcity360.flyweight.StreetLight;
import com.smartcity360.flyweight.StreetLightFactory;
import com.smartcity360.flyweight.StreetLightType;
import com.smartcity360.interpreter.CityPolicy;
import com.smartcity360.interpreter.Context;
import com.smartcity360.interpreter.PolicyParseException;

import java.util.Set;

/** Dependency-free self-checks. Run with: java -cp out com.smartcity360.SmartCity360Tests */
public class SmartCity360Tests {

    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        decoratorTests();
        compositeTests();
        chainTests();
        flyweightTests();
        interpreterTests();

        System.out.printf("%n%d passed, %d failed%n", passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void decoratorTests() {
        DataStream stream = new AuthenticationDecorator(
                new CompressionDecorator(new EncryptionDecorator(new EnergyMeterStream("M1"), "pw")),
                "tok", Set.of("tok"), "secret");
        String wire = stream.transmit("kWh=42.7");
        check("decorator: wire payload is not plaintext", !wire.contains("kWh=42.7"));
        String signed = CompressionDecorator.decompress(EncryptionDecorator.decrypt(wire, "pw"));
        check("decorator: round trip restores payload", "kWh=42.7".equals(AuthenticationDecorator.payloadOf(signed)));
        check("decorator: signature verifies", AuthenticationDecorator.verify(signed, "secret"));
        check("decorator: tampered message fails verification",
                !AuthenticationDecorator.verify(signed.replace("kWh=42.7", "kWh=1.0"), "secret"));
        check("decorator: describe lists layers outermost first",
                stream.describe().startsWith("Authentication") && stream.describe().endsWith("EnergyMeter[M1]"));

        DataStream rogue = new AuthenticationDecorator(new EnergyMeterStream("M2"), "bad", Set.of("tok"), "secret");
        boolean blocked = false;
        try {
            rogue.transmit("x");
        } catch (SecurityException e) {
            blocked = true;
        }
        check("decorator: unauthorised sender blocked", blocked);
        check("decorator: bare meter passes data through", "abc".equals(new EnergyMeterStream("M3").transmit("abc")));
    }

    private static void compositeTests() {
        CityZone street = new CityZone("S", ZoneLevel.STREET).add(new Building("B1", 100)).add(new Building("B2", 50));
        CityZone district = new CityZone("D", ZoneLevel.DISTRICT).add(street).add(new Building("B3", 25));
        CityZone city = new CityZone("C", ZoneLevel.CITY).add(district);
        check("composite: usage sums recursively", city.reportUsage() == 175.0);
        check("composite: same call works on a sub-zone", street.reportUsage() == 150.0);
        street.shutdownPower();
        check("composite: shutdown cascades down", street.reportUsage() == 0.0 && !street.isPoweredOn());
        check("composite: siblings unaffected", city.reportUsage() == 25.0 && city.isPoweredOn());
        city.shutdownPower();
        check("composite: whole city off", !city.isPoweredOn() && city.reportUsage() == 0.0);
    }

    private static void chainTests() {
        ComplaintHandler chain = new LocalStaffHandler();
        chain.setNext(new SupervisorHandler()).setNext(new CityManagerHandler());

        Complaint low = new Complaint(1, "r", "d", Severity.LOW);
        Complaint med = new Complaint(2, "r", "d", Severity.MEDIUM);
        Complaint crit = new Complaint(3, "r", "d", Severity.CRITICAL);
        chain.handle(low);
        chain.handle(med);
        chain.handle(crit);
        check("chain: LOW resolved by Local Staff", "Local Staff".equals(low.getResolvedBy()));
        check("chain: MEDIUM resolved by Supervisor", "Supervisor".equals(med.getResolvedBy()));
        check("chain: CRITICAL resolved by City Manager", "City Manager".equals(crit.getResolvedBy()));
        check("chain: escalation recorded in trail", crit.getTrail().size() == 3);

        ComplaintHandler shortChain = new LocalStaffHandler();
        shortChain.setNext(new SupervisorHandler());
        Complaint orphan = new Complaint(4, "r", "d", Severity.HIGH);
        check("chain: unhandled request reported", !shortChain.handle(orphan) && !orphan.isResolved());
    }

    private static void flyweightTests() {
        StreetLightFactory factory = new StreetLightFactory();
        StreetLight first = null;
        StreetLight last = null;
        for (int i = 0; i < 1000; i++) {
            StreetLightType t = factory.getType("M", 90, 11000, 4000, "s");
            StreetLight l = new StreetLight(i, i, i, t);
            if (i == 0) {
                first = l;
            }
            last = l;
        }
        factory.getType("N", 45, 5000, 3000, "s");
        check("flyweight: 1000 identical lights share one type", factory.typeCount() == 2);
        check("flyweight: same instance reused", first.getType() == last.getType());
        check("flyweight: requests counted", factory.requestCount() == 1001);
        first.switchOn();
        check("flyweight: extrinsic state is per light", first.isOn() && !last.isOn());
    }

    private static void interpreterTests() {
        CityPolicy noise = new CityPolicy("n", "noise <= 55 OR (hour BETWEEN 7 AND 21 AND noise <= 70)");
        check("interpreter: quiet night ok", noise.isSatisfiedBy(new Context().set("noise", 50).set("hour", 23)));
        check("interpreter: loud day ok", noise.isSatisfiedBy(new Context().set("noise", 65).set("hour", 14)));
        check("interpreter: loud night violates", !noise.isSatisfiedBy(new Context().set("noise", 65).set("hour", 23)));

        CityPolicy night = new CityPolicy("p", "hour BETWEEN 22 AND 6");
        check("interpreter: overnight range wraps (23)", night.isSatisfiedBy(new Context().set("hour", 23)));
        check("interpreter: overnight range wraps (3)", night.isSatisfiedBy(new Context().set("hour", 3)));
        check("interpreter: overnight range excludes noon", !night.isSatisfiedBy(new Context().set("hour", 12)));

        CityPolicy prec = new CityPolicy("prec", "a == 1 OR b == 1 AND c == 1");
        check("interpreter: AND binds tighter than OR",
                prec.isSatisfiedBy(new Context().set("a", 1).set("b", 0).set("c", 0)));
        check("interpreter: NOT works",
                new CityPolicy("x", "NOT x > 5").isSatisfiedBy(new Context().set("x", 3)));

        for (String bad : new String[]{"noise <=", "noise <= AND hour", "(noise < 5", "noise $ 5", "", "noise 5"}) {
            boolean rejected = false;
            try {
                new CityPolicy("bad", bad);
            } catch (PolicyParseException e) {
                rejected = true;
            }
            check("interpreter: rejects invalid rule \"" + bad + "\"", rejected);
        }
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("  PASS  " + name);
        } else {
            failed++;
            System.out.println("  FAIL  " + name);
        }
    }
}
