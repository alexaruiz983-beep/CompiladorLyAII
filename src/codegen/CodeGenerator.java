package codegen;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Administra los registros principales de x86 (eax, ebx, ecx, edx)
 * para realizar operaciones y comparaciones en ensamblador.
 */
public class RegisterAllocator {

    private final Deque<String> registrosLibres = new ArrayDeque<>();

    public RegisterAllocator() {
        reiniciar();
    }

    /**
     * Restaura los registros disponibles al iniciar o al entrar a una nueva etiqueta.
     */
    public final void reiniciar() {
        registrosLibres.clear();
        registrosLibres.add("eax");
        registrosLibres.add("ebx");
        registrosLibres.add("ecx");
        registrosLibres.add("edx");
    }

    /**
     * Devuelve el registro acumulador principal (eax) usado en el estilo de clase.
     */
    public String getAcumulador() {
        return "eax";
    }

    /**
     * Devuelve el registro auxiliar (ebx) para multiplicaciones, divisiones o salidas.
     */
    public String getAuxiliar() {
        return "ebx";
    }

    /**
     * Solicita un registro libre de la cola.
     */
    public String pedirRegistro() {
        return registrosLibres.isEmpty() ? "eax" : registrosLibres.pop();
    }

    /**
     * Libera un registro cuando ya terminó de usarse.
     */
    public void liberarRegistro(String reg) {
        if (reg != null && !registrosLibres.contains(reg)) {
            registrosLibres.add(reg);
        }
    }
}
