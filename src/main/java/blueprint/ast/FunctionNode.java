package blueprint.ast;

import java.util.List;
import java.util.Objects;

import com.easyparsingapi.yari.parsec.location.SourceLocation;

public class FunctionNode implements Node {
    
    private IdentifierNode name;
    private SignatureNode signature;
    private BlockNode block;
    private SourceLocation sourceLocation;
    
    public FunctionNode(IdentifierNode name, 
                        SignatureNode signature, 
                        BlockNode block) {
        super();
        this.name = name;
        this.signature = signature;
        this.block = block;
    }

    public IdentifierNode getName() {
        return name;
    }

    public SignatureNode getSignature() {
        return signature;
    }

    public BlockNode getBlock() {
        return block;
    }

    @Override
    public List<Node> astChildren() {
        return Node.childrenAttributes(name, signature, block);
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
        return Objects.hash(block, name, signature, sourceLocation);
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
        FunctionNode other = (FunctionNode) obj;
        return Objects.equals(block, other.block) 
                && Objects.equals(name, other.name)
                && Objects.equals(signature, other.signature)
                && Objects.equals(sourceLocation, other.sourceLocation);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append(getClass().getSimpleName());
        builder.append(" [name=");
        builder.append(name);
        builder.append(", signature=");
        builder.append(signature);
        builder.append(", block=");
        builder.append(block);
        builder.append(", sourceLocation=");
        builder.append(sourceLocation);
        builder.append("]");
        return builder.toString();
    }
    
}