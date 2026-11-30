package com.dnnypck.targets.data.model

/**
 * Demo mode was a global flag that blocked real sends even when a Capacities
 * space was selected. It is removed; leftover state must be cleared on launch.
 */
object DemoMigration {
    const val DEMO_SPACE_ID = "demo-space"

    data class Result(
        val spaces: List<Space>,
        val selectedSpaceId: String?,
        val clearedDemo: Boolean
    )

    fun apply(
        spaces: List<Space>,
        selectedSpaceId: String?,
        demoMode: Boolean
    ): Result {
        val remaining = spaces.filterNot { it.id == DEMO_SPACE_ID }
        val cleared = demoMode || remaining.size != spaces.size
        val selected = selectedSpaceId?.takeIf { id -> remaining.any { it.id == id } }
            ?: remaining.firstOrNull()?.id
        return Result(
            spaces = remaining,
            selectedSpaceId = selected,
            clearedDemo = cleared
        )
    }
}
