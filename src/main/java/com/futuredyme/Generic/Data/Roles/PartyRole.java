package com.futuredyme.Generic.Data.Roles;

import com.futuredyme.Generic.Data.Party.Party;

import java.time.LocalDateTime;

/**
 * Class needs Builder or Factory pattern to safeguard PartyRoleType null exception.
 * */



public interface PartyRole<T> {

    T getRoleType();

    LocalDateTime getStartDate();

    LocalDateTime getThruDate();

    Integer getId();

    String getName();

    Party getParty();
}
