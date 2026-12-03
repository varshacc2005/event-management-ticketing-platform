/**
 * Day 1 - Java Platform Basics:
 * Demonstrates JDK/JRE/JVM runtime inspection, classloader hierarchy,
 * heap memory metrics, and the compilation/execution pipeline.
 */
public class PlatformInfoApp {

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("      DAY 1: JAVA PLATFORM BASICS (JDK/JRE/JVM)     ");
        System.out.println("====================================================");

        // 1. Inspect runtime JDK / JRE / JVM properties
        System.out.println("Java Version      : " + System.getProperty("java.version"));
        System.out.println("Java Vendor       : " + System.getProperty("java.vendor"));
        System.out.println("JRE / Java Home   : " + System.getProperty("java.home"));
        System.out.println("JVM Name          : " + System.getProperty("java.vm.name"));
        System.out.println("JVM Version       : " + System.getProperty("java.vm.version"));
        System.out.println("OS & Architecture : " + System.getProperty("os.name")
                + " (" + System.getProperty("os.arch") + ")");

        // 2. Inspect ClassLoader hierarchy (part of JVM architecture)
        ClassLoader appLoader = PlatformInfoApp.class.getClassLoader();
        ClassLoader platformLoader = (appLoader != null) ? appLoader.getParent() : null;
        ClassLoader bootstrapLoader = (platformLoader != null) ? platformLoader.getParent() : null;

        System.out.println("\n--- JVM ClassLoader Hierarchy ---");
        System.out.println("Application ClassLoader : " + appLoader);
        System.out.println("Platform ClassLoader    : " + platformLoader);
        System.out.println("Bootstrap ClassLoader   : " + bootstrapLoader + " (native C++ root)");

        // 3. Inspect JVM Heap & CPU resources
        Runtime runtime = Runtime.getRuntime();
        long mb = 1024L * 1024L;
        System.out.println("\n--- JVM Runtime Memory Areas ---");
        System.out.println("Available CPU Cores : " + runtime.availableProcessors());
        System.out.println("Total Heap (MB)     : " + (runtime.totalMemory() / mb));
        System.out.println("Free Heap (MB)      : " + (runtime.freeMemory() / mb));
        System.out.println("Max Heap (MB)       : " + (runtime.maxMemory() / mb));

        // 4. Print compilation & execution flow
        System.out.println();
        CompilationFlowSimulator simulator =
                new CompilationFlowSimulator("PlatformInfoApp.java", "PlatformInfoApp");
        simulator.printExecutionPipeline();

        // 5. Command-line arguments passed via 'java'
        System.out.println("\nCommand-line args count: " + args.length);
        for (int i = 0; i < args.length; i++) {
            System.out.println("  arg[" + i + "] = " + args[i]);
        }
    }
}
