package proyecto_lyaII;

import java.util.ArrayList;
import java.util.List;

class ASTNode {
    String etiqueta;
    String tipo; // Tipo decorado: REAL, INTEGER, etc.
    List<ASTNode> hijos = new ArrayList<>();

    ASTNode(String etiqueta, String tipo) {
        this.etiqueta = etiqueta;
        this.tipo = tipo;
    }

    void agregarHijo(ASTNode hijo) {
        if (hijo != null) hijos.add(hijo);
    }

    void imprimir(String espacio) {
        String infoTipo = (tipo != null) ? " [" + tipo + "]" : "";
        System.out.println(espacio + etiqueta + infoTipo);
        for (ASTNode h : hijos) {
            h.imprimir(espacio + "  ");
        }
    }
}
