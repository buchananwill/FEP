package com.futuredyme.Entities.Interfaces;

import java.util.List;

public interface CollectionEntity<
        CollectionE extends CollectionEntity<CollectionE, Item, EntityReferencedByItem, CollectionIdClass>,
        Item extends ItemEntityRead<CollectionE, Item, EntityReferencedByItem>,
        EntityReferencedByItem,
        CollectionIdClass
        >
        extends Identifiable<CollectionIdClass> {

    List<Item> getIntersectionItems();

    Item addItem(EntityReferencedByItem referencedEntity);
}
