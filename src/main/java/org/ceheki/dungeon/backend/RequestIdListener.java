package org.ceheki.dungeon.backend;

@FunctionalInterface
public interface RequestIdListener {
    void onReqId(String reqId);
}
