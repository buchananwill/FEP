package com.futuredyme.Data.Generic.PhysicalAssets;

import com.futuredyme.Data.Generic.Party.Type.GroupOfParties;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;

import java.util.HashSet;
import java.util.Set;

@Entity
public class Room extends ImmoveableAsset {

    @ManyToMany
    private Set<GroupOfParties> utilisers = new HashSet<>();

    public Set<GroupOfParties> getUtilisers() {
        return utilisers;
    }

    public void setUtilisers(Set<GroupOfParties> utilisers) {
        this.utilisers = utilisers;
    }
}
