/**
 * Represents the stages of Java's compilation and execution pipeline.
 */
public class CompilationFlowSimulator {

    private final String sourceFileName;
    private final String className;

    public CompilationFlowSimulator(String sourceFileName, String className) {
        this.sourceFileName = sourceFileName;
        this.className = className;
    }

    /**
     * Prints a step-by-step trace of how javac and java process the program.
     */
    public void printExecutionPipeline() {
        System.out.println("--- Java Compilation & Execution Flow ---");
        System.out.println("1. Source Code   : " + sourceFileName + " (human-readable .java file)");
        System.out.println("2. Compilation   : javac " + sourceFileName + " -> produces " + className + ".class (JVM bytecode)");
        System.out.println("3. Class Loader  : Loads " + className + ".class into JVM Method Area");
        System.out.println("4. Bytecode Verify: Verifies stack discipline, type safety, and access rules");
        System.out.println("5. Execution Engine: Interpreter + JIT compiler execute bytecode on host OS");
    }
}
