package javatozod.schema.attribute;

import lombok.EqualsAndHashCode;
import lombok.ToString;

@ToString
@EqualsAndHashCode
public class NullableAttribute implements Attribute {
    @Override
    public String zodMethod() {
        return "nullable()";
    }
}
