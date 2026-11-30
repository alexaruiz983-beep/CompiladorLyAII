package main;

import codegen.CodeGenerator;
import java.util.Arrays;
import java.util.List;
import optimizer.Optimizer;
import optimizer.TACInstruction;

public class MainTest {
    public static void main(String[] args) {
        String tac =
            "read c1\n" +
            "read c2\n" +
            "read c3\n" +
            "read c4\n" +
            "t1 = c1 + c2\n" +
            "t2 = t1 + c3\n" +
            "t3 = t2 + c4\n" +
            "suma = t3\n" +
            "t4 = suma / 4\n" +
            "promedio = t4\n" +
            "t5 = promedio >= 70\n" +
            "t6 = 1 AND t5\n" +
            "t7 = 0 OR t6\n" +
            "aprobo = t7\n" +
            "write aprobo\n";

        // 1. Parsear y optimizar TAC
        List<TACInstruction> original = TACInstruction.parseAll(tac);
        List<TACInstruction> optimizado = new Optimizer().optimize(original);

        // 2. Generar ensamblador con tu módulo codegen
        CodeGenerator generator = new CodeGenerator();
        String asm = generator.generate(optimizado);

        System.out.println(asm);
        generator.saveToFile("salida.asm", asm);

        // 3. Prueba de excepción controlada
        try {
            generator.generateFromLines(Arrays.asList("t1 = x / 0"));
        } catch (ArithmeticException e) {
            System.out.println("[Excepción validada]: " + e.getMessage());
        }
    }
}
