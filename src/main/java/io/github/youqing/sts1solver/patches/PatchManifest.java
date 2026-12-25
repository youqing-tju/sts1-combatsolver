package io.github.youqing.sts1solver.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;

import java.io.File;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import io.github.youqing.sts1solver.diag.Trace;

/**
 * Patch manifest: log installed patches and whether their target methods exist at startup.
 *
 * <p>Why needed: three serious failures in the project were caused by ineffective patches, then diagnosed only from behavior:
 * <ul>
 *   <li>{@code AbstractDungeon.update()} — not executed while a screen is open;</li>
 *   <li>{@code Hitbox.clicked} — overwritten each frame, so setting it was ineffective;</li>
 *   <li>{@code MonsterRoom.onPlayerEntry} — elite/boss rooms override it, so the superclass patch body is not executed.</li>
 * </ul>
 * The reference explicitly lists every patch as a manifest in {@code Entry.Initialize()}.
 * Our approach scans the JAR automatically; a handwritten manifest inevitably drifts.
 *
 * <p>Also verify that target methods exist, marking renamed/deleted methods with ⚠.
 */
public final class PatchManifest {

    private static final String PACKAGE_PATH = "io/github/youqing/sts1solver/patches/";

    private PatchManifest() {
    }

    public static void report() {
        try {
            List<String> lines = collect();
            Trace.info("PATCHES " + lines.size() + " registered");
            for (String line : lines) {
                if (line.contains("⚠")) {
                    Trace.warn("  " + line);
                } else {
                    Trace.info("  " + line);
                }
            }
        } catch (Throwable t) {
            Trace.error("patch manifest failed", t);
        }
    }

    /** Each entry is {@code Class$Nested -> target.Class#method(params)}, with ⚠ if method is missing. */
    public static List<String> collect() throws Exception {
        List<String> out = new ArrayList<String>();
        for (Class<?> clz : patchClasses()) {
            SpirePatch[] patches = clz.getAnnotationsByType(SpirePatch.class);
            for (SpirePatch p : patches) {
                out.add(describe(clz, p));
            }
        }
        Collections.sort(out);
        return out;
    }

    private static String describe(Class<?> patchClass, SpirePatch p) {
        StringBuilder sb = new StringBuilder();
        Class<?> outer = patchClass.getEnclosingClass();
        sb.append(outer == null ? patchClass.getSimpleName()
                                : outer.getSimpleName() + "." + patchClass.getSimpleName())
          .append(" -> ")
          .append(p.clz().getSimpleName()).append('.').append(p.method());

        Class<?>[] params = p.paramtypez();
        boolean noParams = params.length == 0 || (params.length == 1 && params[0] == void.class);
        if (!noParams) {
            sb.append('(');
            for (int i = 0; i < params.length; i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(params[i].getSimpleName());
            }
            sb.append(')');
        }

        if (!methodExists(p.clz(), p.method(), noParams ? new Class<?>[0] : params)) {
            sb.append("  ⚠ METHOD NOT FOUND");
        }
        return sb.toString();
    }

    private static boolean methodExists(Class<?> type, String name, Class<?>[] params) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (!m.getName().equals(name)) {
                    continue;
                }
                Class<?>[] actual = m.getParameterTypes();
                if (actual.length != params.length) {
                    continue;
                }
                boolean same = true;
                for (int i = 0; i < actual.length; i++) {
                    if (!actual[i].equals(params[i])) {
                        same = false;
                        break;
                    }
                }
                if (same) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Scan this mod's patch package for all classes annotated with @SpirePatch. */
    private static List<Class<?>> patchClasses() throws Exception {
        List<Class<?>> result = new ArrayList<Class<?>>();
        URL location = PatchManifest.class.getProtectionDomain().getCodeSource().getLocation();
        File root = new File(location.toURI());

        List<String> names = new ArrayList<String>();
        if (root.isFile()) {
            JarFile jar = new JarFile(root);
            try {
                Enumeration<JarEntry> entries = jar.entries();
                while (entries.hasMoreElements()) {
                    String n = entries.nextElement().getName();
                    if (n.startsWith(PACKAGE_PATH) && n.endsWith(".class") && n.indexOf('$') < 0) {
                        names.add(n);
                    }
                }
            } finally {
                jar.close();
            }
        } else {
            collectFromDirectory(new File(root, PACKAGE_PATH), names);
        }

        for (String n : names) {
            String cn = n.substring(0, n.length() - ".class".length()).replace('/', '.');
            try {
                // Our patches are nested classes (Outer$Inner), with annotations on nested classes, so inspect one level deeper.
                collectAnnotated(Class.forName(cn, false, PatchManifest.class.getClassLoader()), result);
            } catch (Throwable ignored) {
                // A class-loading failure must not prevent reporting other patches.
            }
        }
        return result;
    }

    private static void collectAnnotated(Class<?> clz, List<Class<?>> out) {
        if (clz.getAnnotationsByType(SpirePatch.class).length > 0) {
            out.add(clz);
        }
        try {
            for (Class<?> nested : clz.getDeclaredClasses()) {
                collectAnnotated(nested, out);
            }
        } catch (Throwable ignored) {
            // Skip nested classes that fail to load.
        }
    }

    private static void collectFromDirectory(File dir, List<String> names) {
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (File f : files) {
            if (f.isDirectory()) {
                collectFromDirectory(f, names);
            } else if (f.getName().endsWith(".class") && f.getName().indexOf('$') < 0) {
                String rel = f.getPath().replace('\\', '/');
                int idx = rel.indexOf(PACKAGE_PATH);
                names.add(rel.substring(idx));
            }
        }
    }
}
