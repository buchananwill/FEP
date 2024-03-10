package com.futuredyme.Data.Generic.Roles.Party;

import com.futuredyme.Data.Generic.Party.Party;

import java.time.LocalDateTime;

/**
 * Class needs Builder or Factory pattern to safeguard PartyRoleType null exception.
 * */



public interface PartyRole<T> {

    T getRoleType();

    LocalDateTime getStartDate();

    LocalDateTime getThruDate();

    Long getId();

    String getName();

    Party getParty();
}
