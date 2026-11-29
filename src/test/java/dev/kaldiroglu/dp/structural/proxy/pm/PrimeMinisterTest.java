package dev.kaldiroglu.dp.structural.proxy.pm;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The point of this class.
 * <p>
 * Three stages, and the tests measure what changes between them: where the screening lives,
 * what type the client holds, and whether the real subject is reached.
 */
class PrimeMinisterTest {

    private static final String REAL = "the bridge on the coast road is closed";
    private static final String FAVOR = "my cousin needs a job at the ministry";
    // FAVOR names both a job and a cousin, so each rule is tested once on its own.
    private static final String JOB_ONLY = "please find my son a job";
    private static final String COUSIN_ONLY = "my cousin wants to meet you";

    @Test
    @DisplayName("stage 1 — the PM screens her own calls, and hears every one of them")
    void stageOne() {
        var pm = new dev.kaldiroglu.dp.structural.proxy.pm.pm1.PM();
        var citizen = new dev.kaldiroglu.dp.structural.proxy.pm.pm1.Citizen("Ayse", pm);

        citizen.tellProblem(REAL);
        citizen.tellProblem(FAVOR);

        assertEquals(2, pm.problemsHeard(), "both calls reached her");
        assertEquals(1, pm.problemsResolved(), "and she screened them herself");
    }

    @Test
    @DisplayName("stage 2 — the screening moved, but the client had to be rewritten")
    void stageTwo() {
        var pm = new dev.kaldiroglu.dp.structural.proxy.pm.pm2.PM();
        var proxy = new dev.kaldiroglu.dp.structural.proxy.pm.pm2.Proxy(pm);
        var citizen = new dev.kaldiroglu.dp.structural.proxy.pm.pm2.Citizen("Bora", proxy);

        citizen.tellProblem(REAL);
        citizen.tellProblem(FAVOR);

        assertEquals(2, proxy.callsScreened());
        assertEquals(1, proxy.callsPassedOn());
        assertEquals(1, pm.problemsHeard(), "one call never reached her");

        // The defect of this stage, in the type system: the two classes are unrelated, so
        // Citizen's field had to change from PM to Proxy.
        Class<?> proxyType = dev.kaldiroglu.dp.structural.proxy.pm.pm2.Proxy.class;
        Class<?> pmType = dev.kaldiroglu.dp.structural.proxy.pm.pm2.PM.class;
        assertFalse(pmType.isAssignableFrom(proxyType), "no shared supertype");
        assertEquals(0, proxyType.getInterfaces().length);

        Field field = Arrays.stream(
                        dev.kaldiroglu.dp.structural.proxy.pm.pm2.Citizen.class.getDeclaredFields())
                .filter(f -> f.getName().equals("proxy")).findFirst().orElseThrow();
        assertSame(proxyType, field.getType(), "the client names the stand-in");
    }

    @Test
    @DisplayName("stage 3 — one interface, and the client holds the interface")
    void stageThree() throws Exception {
        var secretary = new dev.kaldiroglu.dp.structural.proxy.pm.pm3.PMSecretary();
        var citizen = new dev.kaldiroglu.dp.structural.proxy.pm.pm3.Citizen("Ayse", secretary);

        citizen.tellProblem(REAL);
        citizen.tellProblem(FAVOR);
        citizen.askForJob();

        var proxy = (dev.kaldiroglu.dp.structural.proxy.pm.pm3.ProxyPM) secretary.getPM();
        assertEquals(2, proxy.callsScreened());
        assertEquals(1, proxy.callsPassedOn());
        assertEquals(1, proxy.callsRefused());

        // The fix, in the type system: the client's field is the Subject interface.
        Field field = Arrays.stream(
                        dev.kaldiroglu.dp.structural.proxy.pm.pm3.Citizen.class.getDeclaredFields())
                .filter(f -> f.getName().equals("pm")).findFirst().orElseThrow();
        assertSame(dev.kaldiroglu.dp.structural.proxy.pm.pm3.PM.class, field.getType());
    }

    @Test
    @DisplayName("pm3: a request about a job alone is refused")
    void stageThreeRefusesAJob() {
        var real = new dev.kaldiroglu.dp.structural.proxy.pm.pm3.RealPM();
        var proxy = new dev.kaldiroglu.dp.structural.proxy.pm.pm3.ProxyPM(real);

        proxy.listen(JOB_ONLY);

        assertEquals(1, proxy.callsRefused());
        assertEquals(0, real.problemsHeard(), "the request never reached her");
    }

    @Test
    @DisplayName("pm3: a request about a cousin alone is refused")
    void stageThreeRefusesACousin() {
        var real = new dev.kaldiroglu.dp.structural.proxy.pm.pm3.RealPM();
        var proxy = new dev.kaldiroglu.dp.structural.proxy.pm.pm3.ProxyPM(real);

        proxy.listen(COUSIN_ONLY);

        assertEquals(1, proxy.callsRefused());
        assertEquals(0, real.problemsHeard(), "the request never reached her");
    }

    @Test
    @DisplayName("pm4: a request about a job alone is refused, and the PM is not created")
    void stageFourRefusesAJob() {
        var proxy = new dev.kaldiroglu.dp.structural.proxy.pm.pm4.ProxyPM();

        proxy.listen(JOB_ONLY);

        assertEquals(1, proxy.callsRefused());
        assertFalse(proxy.realPMCreated());
    }

    @Test
    @DisplayName("pm4: a request about a cousin alone is refused, and the PM is not created")
    void stageFourRefusesACousin() {
        var proxy = new dev.kaldiroglu.dp.structural.proxy.pm.pm4.ProxyPM();

        proxy.listen(COUSIN_ONLY);

        assertEquals(1, proxy.callsRefused());
        assertFalse(proxy.realPMCreated());
    }

    @Test
    @DisplayName("the proxy is substitutable and the real subject is unreachable")
    void substitutable() {
        var secretary = new dev.kaldiroglu.dp.structural.proxy.pm.pm3.PMSecretary();

        assertTrue(dev.kaldiroglu.dp.structural.proxy.pm.pm3.PM.class
                .isAssignableFrom(dev.kaldiroglu.dp.structural.proxy.pm.pm3.ProxyPM.class));
        assertTrue(dev.kaldiroglu.dp.structural.proxy.pm.pm3.PM.class
                .isAssignableFrom(dev.kaldiroglu.dp.structural.proxy.pm.pm3.RealPM.class));

        // The secretary hands out the proxy, never the real subject.
        assertTrue(secretary.getPM() instanceof dev.kaldiroglu.dp.structural.proxy.pm.pm3.ProxyPM);
    }

    @Test
    @DisplayName("the secretary creates the Prime Minister on the first getPM, and only once")
    void createdLazily() {
        var secretary = new dev.kaldiroglu.dp.structural.proxy.pm.pm3.PMSecretary();

        assertFalse(secretary.hasBeenAskedForThePM());
        secretary.getPM();
        assertTrue(secretary.hasBeenAskedForThePM());
        assertSame(secretary.getPM(), secretary.getPM(), "and only once");
    }

    @Test
    @DisplayName("a proxy may answer entirely by itself — findJob never reaches the PM")
    void answeredWithoutForwarding() {
        var real = new dev.kaldiroglu.dp.structural.proxy.pm.pm3.RealPM();
        var proxy = new dev.kaldiroglu.dp.structural.proxy.pm.pm3.ProxyPM(real);

        proxy.findJob("Bora");

        // No decorator would do this: the subject was not consulted at all.
        assertEquals(0, real.problemsHeard());
        assertEquals(0, proxy.callsPassedOn());
    }

    @Test
    @DisplayName("a proxy must stand in front of something")
    void nullSubjectIsRejected() {
        assertThrows(NullPointerException.class,
                () -> new dev.kaldiroglu.dp.structural.proxy.pm.pm3.ProxyPM(null));
    }

    @Test
    @DisplayName("pm4: a refused call and findJob do not create the Prime Minister, and the first forwarded call does")
    void createdOnTheFirstForwardedCall() {
        var proxy = new dev.kaldiroglu.dp.structural.proxy.pm.pm4.ProxyPM();
        var citizen = new dev.kaldiroglu.dp.structural.proxy.pm.pm4.Citizen("Bora", proxy);
        assertFalse(proxy.realPMCreated());

        citizen.tellProblem("my cousin needs a job at the ministry");
        citizen.askForJob();
        assertFalse(proxy.realPMCreated());

        citizen.tellProblem("the bridge on the coast road is closed");
        assertTrue(proxy.realPMCreated());
        assertEquals(2, proxy.callsScreened());
        assertEquals(1, proxy.callsPassedOn());
        assertEquals(1, proxy.callsRefused());
    }

    @Test
    @DisplayName("pm4: Citizen depends only on PM, the same as a client of the interface in any stage")
    void theClientKnowsOnlyTheInterface() throws Exception {
        var pm = dev.kaldiroglu.dp.structural.proxy.pm.pm4.PM.class;
        var citizen = dev.kaldiroglu.dp.structural.proxy.pm.pm4.Citizen.class;
        assertNotNull(citizen.getConstructor(String.class, pm));
        assertEquals(1, citizen.getConstructors().length);
        assertSame(pm, citizen.getDeclaredField("pm").getType());
    }

    @Test
    @DisplayName("pm4: the real subject is package-private, so code outside the package cannot reach it")
    void theRealSubjectIsNotPublic() throws Exception {
        Class<?> real = Class.forName("dev.kaldiroglu.dp.structural.proxy.pm.pm4.RealPM");
        assertFalse(java.lang.reflect.Modifier.isPublic(real.getModifiers()));
    }

    @Test
    @DisplayName("pm3 still has three faults: Citizen names PMSecretary, RealPM is public, and the first citizen creates the PM")
    void stageThreeLimits() throws Exception {
        var citizen = dev.kaldiroglu.dp.structural.proxy.pm.pm3.Citizen.class;
        var secretaryType = dev.kaldiroglu.dp.structural.proxy.pm.pm3.PMSecretary.class;
        assertNotNull(citizen.getConstructor(String.class, secretaryType));
        assertTrue(java.lang.reflect.Modifier.isPublic(
                dev.kaldiroglu.dp.structural.proxy.pm.pm3.RealPM.class.getModifiers()));

        var secretary = new dev.kaldiroglu.dp.structural.proxy.pm.pm3.PMSecretary();
        new dev.kaldiroglu.dp.structural.proxy.pm.pm3.Citizen("Ayse", secretary);
        assertTrue(secretary.hasBeenAskedForThePM());
    }

    @Test
    @DisplayName("pm3.ScreeningMain says the Prime Minister exists before any call")
    void screeningMainStatesWhenThePMIsCreated() {
        var out = new java.io.ByteArrayOutputStream();
        var original = System.out;
        System.setOut(new java.io.PrintStream(out));
        try {
            dev.kaldiroglu.dp.structural.proxy.pm.pm3.ScreeningMain.main(new String[0]);
        } finally {
            System.setOut(original);
        }
        String printed = out.toString();

        assertTrue(printed.contains("calls screened : 2"), printed);
        assertTrue(printed.contains("passed on      : 1"), printed);
        assertTrue(printed.contains("refused        : 1"), printed);
        assertTrue(printed.contains("created when"), printed);
        assertFalse(printed.contains("did not exist"), printed);
    }
}
