package codegen;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Administra las variables y temporales que necesitan espacio en memoria
 * dentro de la sección .data del código ensamblador.
 */
public class MemoryManager {

    private final Set<String> variables = new LinkedHashSet<>();

    /**
     * Registra una variable o temporal si no es un número ni una palabra reservada.
     */
    public void registrarVariable(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        String limpio = token.trim();

        // Ignorar números enteros/decimales, booleanos literales y etiquetas (L1, L2...)
        if (limpio.matches("-?\\d+(\\.\\d+)?")
                || limpio.equalsIgnoreCase("TRUE")
                || limpio.equalsIgnoreCase("FALSE")
                || limpio.matches("L\\d+")) {
            return;
        }

        variables.add(limpio);
    }

    /**
     * Genera el bloque "section .data" declarando cada variable de 32 bits (dd 0).
     */
    public String generarSeccionData() {
        StringBuilder sb = new StringBuilder();
        sb.append("section .data\n");
        for (String var : variables) {
            sb.append("    ").append(var).append(" dd 0\n");
        }
        return sb.toString();
    }

    public void limpiar() {
        variables.clear();
    }
}
