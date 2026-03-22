package com.orion.orionclaw.accessibility

/**
 * Manages element references from the last snapshot.
 * Tools use ref IDs (e.g. "e5") to identify elements for actions.
 */
class RefManager {

    private var currentRefs: List<SnapshotBuilder.ElementRef> = emptyList()

    fun updateRefs(refs: List<SnapshotBuilder.ElementRef>) {
        currentRefs = refs
    }

    fun getRef(refId: String): SnapshotBuilder.ElementRef? {
        return currentRefs.find { it.ref == refId }
    }

    fun clear() {
        currentRefs = emptyList()
    }

    fun size(): Int = currentRefs.size
}
