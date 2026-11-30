package ast;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa: identifier_list : type (INTEGER | REAL | BOOLEAN)
 */
public class DeclarationNode {
    public List<String> identifiers = new ArrayList<>();
    public String type;

    public DeclarationNode(String type) {
        this.type = type;
    }
}
