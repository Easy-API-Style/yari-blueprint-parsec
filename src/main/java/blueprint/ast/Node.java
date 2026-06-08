package blueprint.ast;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

import com.easyparsingapi.yari.parsec.location.SourceLocalisable;
import com.easyparsingapi.yari.parsec.location.SourceLocation;

public interface Node extends SourceLocalisable {
    
    public default Stream<Node> astStream() {
        Stream<Node> result = Stream.of(this);
        for (final Node astNode : astChildren()) {
            result = Stream.concat(result, astNode.astStream());
        }
        return result;
    }
    
    public List<Node> astChildren();
    
    @Override
    public SourceLocation getSourceLocation();
    
    @Override
    public void setSourceLocation(SourceLocation sourceLocation);
    
    /*
     * 
     * STATIC
     * 
     */
    public static List<Node> childrenAttributes(final Object... attributes) {
        final List<Node> result = new ArrayList<>();
        if (attributes != null) {
            for (final Object attribute : attributes) {
                if (attribute instanceof Collection<?> collection) {
                    for (final Object value : collection) {
                        if (value instanceof Node node) {
                             result.add(node);
                        }
                    }
                }
                else {
                    if (attribute instanceof Node node) {
                        result.add(node);
                    }
                }
            }
        }
        return result;
    }
    
}