package ast;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa: declaration_part statement_part
 */
public class BlockNode {
    public List<DeclarationNode> declarations = new ArrayList<>();
    public List<Object> statements = new ArrayList<>();
}
