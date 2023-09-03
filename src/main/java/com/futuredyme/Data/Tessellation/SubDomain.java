package com.futuredyme.Data.Tessellation;

import java.util.Set;

/** The rule of a subdomain is: one item must occupy the entire subdomain.
 *  If part of the subdomain becomes unavailable, the whole subdomain is unavailable.
 * @Attributes: size, in Domain Units. Availability - boolean.
 * @Methods: assign(owner?), checkAvailability().
 * */
public interface SubDomain<U extends Comparable<U>> {

    int getSize();

    Set<U> getUnits();
}
