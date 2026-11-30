package codegen;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import optimizer.TACInstruction;

/**
 * Fase 4: Generador de Código Ensamblador (x86 / NASM).
 * Recibe las instrucciones TAC optimizadas y genera el archivo ensamblador final.
 */
public class CodeGenerator {

    private final MemoryManager memoryManager = new MemoryManager();
    private final RegisterAllocator registerAllocator = new RegisterAllocator();
    private int labelCount = 1;

    private String nuevaEtiquetaCondicion() {
        return "L_COND_" + (labelCount++);
    }

    /**
     * Método principal: recibe la lista de TACInstruction del paquete optimizer
     * y devuelve el código ensamblador completo.
     */
    public String generate(List<TACInstruction> instructions) {
        if (instructions == null) {
            throw new IllegalArgumentException("Error en CodeGenerator: la lista de instrucciones TAC es nula.");
        }

        List<String> lineas = new ArrayList<>();
        for (TACInstruction ins : instructions) {
            if (ins == null || ins.kind == null) continue;

            switch (ins.kind) {
                case LABEL:
                    lineas.add(ins.result + ":");
                    break;
                case GOTO:
                    lineas.add("goto " + ins.result);
                    break;
                case IF_GOTO:
                    lineas.add("if " + ins.arg1 + " goto " + ins.result);
                    break;
                case READ:
                    lineas.add("read " + ins.result);
                    break;
                case WRITE:
                    lineas.add("write " + ins.arg1);
                    break;
                case ASSIGN:
                    lineas.add(ins.result + " = " + ins.arg1);
                    break;
                case BINARY:
                    lineas.add(ins.result + " = " + ins.arg1 + " " + ins.op + " " + ins.arg2);
                    break;
            }
        }
        return generateFromLines(lineas);
    }

    /**
     * Traduce líneas de código intermedio (TAC) a ensamblador x86/NASM.
     */
    public String generateFromLines(List<String> tacLines) {
        if (tacLines == null) {
            throw new IllegalArgumentException("Error en CodeGenerator: las líneas TAC son nulas.");
        }

        memoryManager.limpiar();
        registerAllocator.reiniciar();
        labelCount = 1;

        StringBuilder textSection = new StringBuilder();
        textSection.append("section .text\n");
        textSection.append("global _start\n");
        textSection.append("_start:\n");

        for (String raw : tacLines) {
            if (raw == null) continue;

            String line = raw.trim().replaceFirst("^\\d+:\\s*", "").replace(":=", "=");
            if (line.isEmpty() || line.startsWith("//") || line.startsWith(";")) continue;

            // 1. Etiqueta (ej. L1:)
            if (line.endsWith(":")) {
                registerAllocator.reiniciar();
                textSection.append(line).append("\n");
                continue;
            }

            // 2. Salto incondicional (ej. goto L2)
            if (line.toLowerCase().startsWith("goto ")) {
                String destino = line.substring(5).trim();
                validarOperando(destino);
                textSection.append("    jmp ").append(destino).append("\n");
                continue;
            }

            // 3. Salto condicional (ej. if t1 goto L1)
            if (line.toLowerCase().startsWith("if ") && line.toLowerCase().contains(" goto ")) {
                String[] partes = line.substring(3).split("(?i)\\s+goto\\s+");
                if (partes.length != 2) {
                    throw new IllegalArgumentException("Instrucción IF inválida en TAC: " + line);
                }
                String cond = partes[0].trim();
                String etiqueta = partes[1].trim();
                validarOperando(cond);
                memoryManager.registrarVariable(cond);

                String acc = registerAllocator.getAcumulador();
                textSection.append("    mov ").append(acc).append(", ").append(cond).append("\n");
                textSection.append("    cmp ").append(acc).append(", 0\n");
                textSection.append("    jne ").append(etiqueta).append("\n");
                continue;
            }

            // 4. Lectura de entrada (read x)
            if (line.toLowerCase().startsWith("read ")) {
                String var = line.substring(5).trim();
                validarOperando(var);
                memoryManager.registrarVariable(var);

                textSection.append("    ; read ").append(var).append("\n");
                textSection.append("    mov eax, 0          ; sys_read\n");
                textSection.append("    mov edi, 0          ; stdin\n");
                textSection.append("    mov rsi, ").append(var).append("\n");
                textSection.append("    mov rdx, 4\n");
                textSection.append("    syscall\n");
                continue;
            }

            // 5. Escritura de salida (write x)
            if (line.toLowerCase().startsWith("write ")) {
                String val = line.substring(6).trim();
                validarOperando(val);
                memoryManager.registrarVariable(val);

                String acc = registerAllocator.getAcumulador();
                String aux = registerAllocator.getAuxiliar();
                textSection.append("    ; write ").append(val).append("\n");
                textSection.append("    mov ").append(acc).append(", ").append(val).append("\n");
                textSection.append("    mov ").append(aux).append(", ").append(acc).append("\n");
                continue;
            }

            // 6. Asignación u operación binaria (dest = expr)
            if (line.contains("=")) {
                String[] partes = line.split("=", 2);
                String dest = partes[0].trim();
                String expr = partes[1].trim();

                validarOperando(dest);
                if (expr.isEmpty()) {
                    throw new IllegalArgumentException("Expresión vacía en asignación: " + line);
                }
                memoryManager.registrarVariable(dest);

                String[] tokens = expr.split("\\s+");
                if (tokens.length == 1) {
                    String arg1 = tokens[0];
                    validarOperando(arg1);
                    memoryManager.registrarVariable(arg1);

                    String acc = registerAllocator.getAcumulador();
                    textSection.append("    mov ").append(acc).append(", ").append(arg1).append("\n");
                    textSection.append("    mov ").append(dest).append(", ").append(acc).append("\n");

                } else if (tokens.length == 3) {
                    String arg1 = tokens[0];
                    String op = tokens[1].toUpperCase();
                    String arg2 = tokens[2];

                    validarOperando(arg1);
                    validarOperando(arg2);
                    memoryManager.registrarVariable(arg1);
                    memoryManager.registrarVariable(arg2);

                    emitirOperacionBinaria(textSection, dest, arg1, op, arg2);
                } else {
                    throw new IllegalArgumentException("Expresión TAC no soportada: '" + line + "'");
                }
                continue;
            }

            throw new IllegalArgumentException("Instrucción TAC desconocida: '" + line + "'");
        }

        // Salida limpia del programa en Linux x86_64
        textSection.append("    mov eax, 60         ; sys_exit\n");
        textSection.append("    xor edi, edi\n");
        textSection.append("    syscall\n");

        return memoryManager.generarSeccionData() + "\n" + textSection.toString();
    }

    private void emitirOperacionBinaria(StringBuilder out, String dest, String arg1, String op, String arg2) {
        String acc = registerAllocator.getAcumulador(); // eax
        String aux = registerAllocator.getAuxiliar();   // ebx

        switch (op) {
            case "+":
                out.append("    mov ").append(acc).append(", ").append(arg1).append("\n");
                out.append("    add ").append(acc).append(", ").append(arg2).append("\n");
                out.append("    mov ").append(dest).append(", ").append(acc).append("\n");
                break;

            case "-":
                out.append("    mov ").append(acc).append(", ").append(arg1).append("\n");
                out.append("    sub ").append(acc).append(", ").append(arg2).append("\n");
                out.append("    mov ").append(dest).append(", ").append(acc).append("\n");
                break;

            case "*":
                out.append("    mov ").append(acc).append(", ").append(arg1).append("\n");
                out.append("    mov ").append(aux).append(", ").append(arg2).append("\n");
                out.append("    imul ").append(acc).append(", ").append(aux).append("\n");
                out.append("    mov ").append(dest).append(", ").append(acc).append("\n");
                break;

            case "/":
                if (arg2.equals("0")) {
                    throw new ArithmeticException("Error en ensamblador: división entre cero detectada.");
                }
                out.append("    mov ").append(acc).append(", ").append(arg1).append("\n");
                out.append("    cdq\n");
                out.append("    mov ").append(aux).append(", ").append(arg2).append("\n");
                out.append("    idiv ").append(aux).append("\n");
                out.append("    mov ").append(dest).append(", ").append(acc).append("\n");
                break;

            case "AND":
                out.append("    mov ").append(acc).append(", ").append(arg1).append("\n");
                out.append("    and ").append(acc).append(", ").append(arg2).append("\n");
                out.append("    mov ").append(dest).append(", ").append(acc).append("\n");
                break;

            case "OR":
                out.append("    mov ").append(acc).append(", ").append(arg1).append("\n");
                out.append("    or ").append(acc).append(", ").append(arg2).append("\n");
                out.append("    mov ").append(dest).append(", ").append(acc).append("\n");
                break;

            case "=":
            case "<>":
            case "<":
            case "<=":
            case ">":
            case ">=":
                String lTrue = nuevaEtiquetaCondicion();
                String lEnd = nuevaEtiquetaCondicion();
                out.append("    mov ").append(acc).append(", ").append(arg1).append("\n");
                out.append("    cmp ").append(acc).append(", ").append(arg2).append("\n");
                out.append("    ").append(saltoRelacional(op)).append(" ").append(lTrue).append("\n");
                out.append("    mov ").append(acc).append(", 0\n");
                out.append("    jmp ").append(lEnd).append("\n");
                out.append(lTrue).append(":\n");
                out.append("    mov ").append(acc).append(", 1\n");
                out.append(lEnd).append(":\n");
                out.append("    mov ").append(dest).append(", ").append(acc).append("\n");
                break;

            default:
                throw new IllegalArgumentException("Operador no soportado en ensamblador: '" + op + "'");
        }
    }

    private String saltoRelacional(String op) {
        switch (op) {
            case "=":  return "je";
            case "<>": return "jne";
            case "<":  return "jl";
            case "<=": return "jle";
            case ">":  return "jg";
            case ">=": return "jge";
            default:   throw new IllegalArgumentException("Operador relacional no válido: " + op);
        }
    }

    private void validarOperando(String token) {
        if (token == null || token.isBlank() || token.equals("+") || token.equals("-")
                || token.equals("*") || token.equals("/") || token.equals("=")) {
            throw new IllegalArgumentException("Operando inválido en TAC: '" + token + "'");
        }
    }

    /**
     * Guarda el código ensamblador generado en un archivo .asm
     */
    public void saveToFile(String fileName, String assemblyCode) {
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(assemblyCode);
            System.out.println("[INFO]: Archivo ensamblador guardado en '" + fileName + "'.");
        } catch (IOException e) {
            System.err.println("Error al guardar archivo .asm: " + e.getMessage());
        }
    }
}
