package com.futuredyme.Entities.Interfaces;

import java.util.List;
import java.util.UUID;

public interface CollectionEntity<
        CollectionE extends CollectionEntity<CollectionE, Item, EntityReferencedByItem>,
        Item extends ItemEntityRead<CollectionE, Item, EntityReferencedByItem>,
        EntityReferencedByItem
        >
        extends Identifiable<UUID> {

    List<Item> getIntersectionItems();
}
