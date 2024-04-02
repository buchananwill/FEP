package com.futuredyme.Data.Generic.Interfaces;

import java.util.List;

public interface SelfPatchingEntity<Entity, Dto> {

    List<PatchFromDto<Entity, Dto>> getPatchOperationList();

}
