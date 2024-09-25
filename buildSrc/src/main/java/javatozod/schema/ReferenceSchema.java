package javatozod.schema;

import javatozod.schema.attribute.Attribute;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.Set;

import static javatozod.JavaToZodConverter.ZOD_ANY;

@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class ReferenceSchema extends Schema {
    private final String reference;

    public ReferenceSchema(String reference, Set<Attribute> attributes) {
        super(attributes);
        this.reference = reference;
    }

    @Override
    protected String zodType() {
        throw new UnsupportedOperationException("Implements asZodSchema(String prefix) directly");
    }

    @Override
    public String asZodSchema(String prefix) {
        String writtenAttributes = Attribute.writeAttributes(getAttributes());
        if (reference.equals(ZOD_ANY)) {
            return prefix + reference + writtenAttributes;
        }
        return prefix + "lazy(() => " + reference + writtenAttributes + ")";
    }
}
