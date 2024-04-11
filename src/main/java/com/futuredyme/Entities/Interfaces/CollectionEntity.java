package com.futuredyme.Entities.Interfaces;

import java.util.List;

public interface CollectionEntity<
        CollectionE extends CollectionEntity<CollectionE, IdClass, Item, EntityReferencedByItem>,
        IdClass,
        Item extends ItemEntityRead<CollectionE, IdClass, Item, EntityReferencedByItem>,
        EntityReferencedByItem
        >
        extends Identifiable<IdClass> {

    List<Item> getIntersectionItems();
}
