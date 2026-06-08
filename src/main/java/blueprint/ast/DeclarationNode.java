package blueprint.ast;

import java.util.List;
import java.util.Objects;

import com.easyparsingapi.yari.parsec.location.SourceLocation;

public class DeclarationNode implements Node {
    
    private IdentifierNode type;
    private IdentifierNode name;
    private Node value;
    private SourceLocation sourceLocation;
    
    public DeclarationNode(IdentifierNode type, 
                           IdentifierNode name,
                           Node value) {
        super();
        this.type = type;
        this.name = name;
        this.value = value;
    }
    
    public IdentifierNode getType() {
        return type;
    }

    public IdentifierNode getName() {
        return name;
    }

    public Node getValue() {
        return value;
    }

    @Override
    public List<Node> astChildren() {
        return Node.childrenAttributes(type, name, value);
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
        return Objects.hash(name, sourceLocation, type, value);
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
        DeclarationNode other = (DeclarationNode) obj;
        return Objects.equals(name, other.name) 
                && Objects.equals(sourceLocation, other.sourceLocation)
                && Objects.equals(type, other.type)
                && Objects.equals(value, other.value);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append(getClass().getSimpleName());
        builder.append(" [type=");
        builder.append(type);
        builder.append(", name=");
        builder.append(name);
        builder.append(", value=");
        builder.append(value);
        builder.append(", sourceLocation=");
        builder.append(sourceLocation);
        builder.append("]");
        return builder.toString();
    }
    
}