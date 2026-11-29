package com.example.androidapp.ui.components

import com.example.androidapp.domain.model.Level

/**
 * The joints an exercise reported painful (ROADMAP N63): every control is addressed by the joint and
 * side it acts on, and each level chip by the level it states as well (N381).
 */
internal object RatingTags {
    /** The control that opens the joint picker. */
    const val JOINT_ADD = "${RATING_JOINT_TAG_PREFIX}_add"

    /** One option of the picker, addressed by the `Joint` and `Side` names. */
    fun jointOption(site: String) = "${RATING_JOINT_TAG_PREFIX}_option_$site"

    /** One picked joint's row. */
    fun jointRow(site: String) = "${RATING_JOINT_TAG_PREFIX}_row_$site"

    /** One level chip in that row: four share a joint, so the level is part of the tag. */
    fun jointLevel(site: String, level: Level) =
        "${RATING_JOINT_TAG_PREFIX}_level_${site}_${level.name}"

    /** Takes the joint off the list. */
    fun jointRemove(site: String) = "${RATING_JOINT_TAG_PREFIX}_remove_$site"
}
