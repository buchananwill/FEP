package javatozod.schema.attribute;

import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString
@EqualsAndHashCode
public class IntegerAttribute implements Attribute {
    @Override
    public String zodMethod() {
        return "int()";
    }
}
