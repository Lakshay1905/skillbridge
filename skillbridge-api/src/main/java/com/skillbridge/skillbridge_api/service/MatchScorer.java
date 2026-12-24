package com.skillbridge.skillbridge_api.service;

import java.util.HashSet;
import java.util.Set;

public final class MatchScorer {

    private MatchScorer() {
    }

    public static int score(Set<Long> myOffered, Set<Long> myWanted,
                            Set<Long> theirOffered, Set<Long> theirWanted) {
        if (myWanted.isEmpty() || theirWanted.isEmpty()) return 0;
        double forward = 100.0 * overlap(myWanted, theirOffered) / myWanted.size();
        double reverse = 100.0 * overlap(theirWanted, myOffered) / theirWanted.size();
        return (int) Math.round((forward + reverse) / 2);
    }

    public static int overlap(Set<Long> a, Set<Long> b) {
        Set<Long> common = new HashSet<>(a);
        common.retainAll(b);
        return common.size();
    }
}
