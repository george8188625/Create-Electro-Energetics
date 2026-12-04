package com.george_vi.electroenergetics.simulation.util;

import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;

import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.*;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * Дифференциальный тест: классы решателей из СТАРОГО мода (NeoForge 1.21.1, jar берётся из -Dee.reference.jar
 * или $EE_REFERENCE_JAR) загружаются отдельным загрузчиком и сравниваются с портом на случайных матрицах.
 * Без jar тест пропускается.
 */
class OldModDifferentialTest {
    private static ClassLoader oldLoader;
    private static boolean checked;

    private static synchronized ClassLoader old() throws Exception {
        if (oldLoader != null || checked) return oldLoader;
        checked = true;
        String path = System.getProperty("ee.reference.jar", System.getenv("EE_REFERENCE_JAR"));
        if (path == null || !Files.exists(Path.of(path))) {
            System.err.println("OldModDifferentialTest: нет эталонного jar (EE_REFERENCE_JAR), сравнение пропущено");
            return null;
        }
        ClassLoader parent = OldModDifferentialTest.class.getClassLoader();
        oldLoader = new URLClassLoader(new URL[]{Path.of(path).toUri().toURL()}, parent) {
            @Override protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                // child-first только для простых классов симуляции старого мода
                if (name.startsWith("com.george_vi.electroenergetics.simulation.util.")) {
                    synchronized (getClassLoadingLock(name)) {
                        Class<?> c = findLoadedClass(name);
                        if (c == null) c = findClass(name);
                        if (resolve) resolveClass(c);
                        return c;
                    }
                }
                return super.loadClass(name, resolve);
            }
        };
        return oldLoader;
    }

    private static Object buildMatrix(ClassLoader cl, int n, long seed) throws Exception {
        Class<?> sm = Class.forName("com.george_vi.electroenergetics.simulation.util.SparseMatrix", true, cl);
        Object a = sm.getConstructor(int.class).newInstance(n);
        Method set = sm.getMethod("set", int.class, int.class, double.class); // в старом jar нет add()
        Random r = new Random(seed);
        double[][] m = new double[n][n];
        double[] diag = new double[n];
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++) {
                if (r.nextInt(3) != 0) continue;
                double g = 0.01 + r.nextDouble() * 10;
                m[i][j] -= g; m[j][i] -= g;
                diag[i] += g; diag[j] += g;
            }
        for (int i = 0; i < n; i++) m[i][i] += diag[i] + 0.1 + r.nextDouble();
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                if (m[i][j] != 0) set.invoke(a, i, j, m[i][j]);
        return a;
    }

    private static double[] rhs(int n, long seed) {
        Random r = new Random(seed ^ 0x5DEECE66DL);
        double[] b = new double[n];
        for (int i = 0; i < n; i++) b[i] = r.nextDouble() * 200 - 100;
        return b;
    }

    private static double[] solveWith(ClassLoader cl, String solver, int n, long seed, boolean iterative) throws Exception {
        Class<?> s = Class.forName("com.george_vi.electroenergetics.simulation.util." + solver, true, cl);
        Class<?> sm = Class.forName("com.george_vi.electroenergetics.simulation.util.SparseMatrix", true, cl);
        Object a = buildMatrix(cl, n, seed);
        if (iterative)
            return (double[]) s.getMethod("solve", sm, double[].class, double[].class, double.class, int.class).invoke(null, a, rhs(n, seed), new double[n], 1e-12, 10 * n + 100);
        return (double[]) s.getMethod("solve", sm, double[].class).invoke(null, a, rhs(n, seed));
    }

    private void compare(String solver, int n, long seed, boolean iterative, double tol) throws Exception {
        ClassLoader newCl = OldModDifferentialTest.class.getClassLoader();
        if (old() == null) return; // эталона нет: сравнивать не с чем
        double[] expected = solveWith(old(), solver, n, seed, iterative);
        double[] actual = solveWith(newCl, solver, n, seed, iterative);
        assertThat(actual).hasSameSizeAs(expected);
        for (int i = 0; i < n; i++)
            assertThat(actual[i]).as("%s[%d] n=%d seed=%d", solver, i, n, seed).isCloseTo(expected[i], within(tol * Math.max(1, Math.abs(expected[i]))));
    }

    @Property(tries = 150) void luMatchesOldMod(@ForAll @IntRange(min = 2, max = 40) int n, @ForAll long seed) throws Exception { compare("LUSolver", n, seed, false, 1e-12); }
    @Property(tries = 150) void choleskyMatchesOldMod(@ForAll @IntRange(min = 2, max = 40) int n, @ForAll long seed) throws Exception { compare("CholeskySolver", n, seed, false, 1e-12); }
    @Property(tries = 150) void bicgstabMatchesOldMod(@ForAll @IntRange(min = 2, max = 40) int n, @ForAll long seed) throws Exception { compare("BiCGStabSolver", n, seed, true, 1e-9); }
}
