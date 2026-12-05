package eu.kanade.tachiyomi.ui.reader.model

/** Explicit selections seek once; continuous scrolling and neighbour refreshes keep their viewport. */
fun shouldMoveToRequestedPage(
    previousChapterId: Long?,
    currentChapterId: Long,
    isExplicitNavigation: Boolean,
): Boolean = previousChapterId != currentChapterId && (previousChapterId == null || isExplicitNavigation)
