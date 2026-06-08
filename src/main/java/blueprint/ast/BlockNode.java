package blueprint.ast;

import java.util.List;
import java.util.Objects;

import com.easyparsingapi.yari.parsec.location.SourceLocation;

public class BlockNode implements Node {
    
    private List<Node> declarations;
    private SourceLocation sourceLocation;
    
    public BlockNode(List<Node> declarations) {
        super();
        this.declarations = declarations;
    }
    
    public List<Node> getDeclarations() {
        return declarations;
    }

    public void setDeclarations(List<Node> declarations) {
        this.declarations = declarations;
    }

    @Override
    public List<Node> astChildren() {
        return Node.childrenAttributes(declarations);
    }

    @Override
    public SourceLocation getSourceLocation() {
        return sourceLocation;
    }

    @Override
    public void setSourceLocation(SourceLocation sourceLocation) {
        this.sourceLocation = sourceLocation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(declarations, sourceLocation);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        BlockNode other = (BlockNode) obj;
        return Objects.equals(declarations, other.declarations)
                && Objects.equals(sourceLocation, other.sourceLocation);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append(getClass().getSimpleName());
        builder.append(" [declarations=");
        builder.append(declarations);
        builder.append(", sourceLocation=");
        builder.append(sourceLocation);
        builder.append("]");
        return builder.toString();
    }
    
}