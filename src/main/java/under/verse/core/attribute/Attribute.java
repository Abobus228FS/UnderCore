package under.verse.core.attribute;

import under.verse.core.entity.Entity;

public class Attribute {

    private final Attributeable entity;
    private final AttributeType type;

    public Attribute(AttributeType type, Attributeable entity) {
        this.type = type;
        this.entity = entity;
    }
}
