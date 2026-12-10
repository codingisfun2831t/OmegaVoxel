package com.codingisfun2831t.omegavoxel;

/**
 * Exception when parsing a NBT file using NBTCompoundHelper.
 */
public class NBTParseException extends Exception {
    public final NBTCompoundHelper helper;
    public final String badKey;
    public final String reason;

    public NBTParseException(NBTCompoundHelper helper, String badKey, String reason) {
        super(String.format("%s: Key %s was invalid: %s", helper.type, badKey, reason));
        this.helper = helper;
        this.badKey = badKey;
        this.reason = reason;
    }
}
