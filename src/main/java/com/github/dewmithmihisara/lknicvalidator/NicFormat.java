package com.github.dewmithmihisara.lknicvalidator;

/**
 * Indicates which NIC format was detected.
 * <ul>
 *   <li>{@link #OLD} — 9 digits followed by an optional V or X (pre-2016)</li>
 *   <li>{@link #NEW} — 12 digits (2016 onwards)</li>
 * </ul>
 */
public enum NicFormat {
    /** 9-digit NIC with trailing V or X (pre-2016). */
    OLD,
    /** 12-digit NIC (2016 onwards). */
    NEW
}
