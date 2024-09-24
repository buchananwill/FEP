package javatozod.schema;

import javatozod.schema.attribute.Attribute;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.Set;

@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class RecordSchema extends Schema {
    private final Schema componentType;

    public RecordSchema(Schema componentType, Set<Attribute> attributes) {
        super(attributes);
        this.componentType = componentType;
    }

    @Override
    protected String zodType(String prefix) {
        return prefix + "record(" + componentType.asZodSchema(prefix) + ")";
    }

    @Override
    protected String zodType() {
        throw new UnsupportedOperationException("Implements zodType(String prefix) directly");
    }
}
