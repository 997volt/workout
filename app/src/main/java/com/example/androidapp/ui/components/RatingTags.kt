package com.example.androidapp.ui.components

/**
 * The joints an exercise reported painful (ROADMAP N63): every control is addressed by the joint and
 * side it acts on, and the pair that steps its level sits beside the value on the same row (N381).
 */
internal object RatingTags {
    /** The control that opens the joint picker. */
    const val JOINT_ADD = "${RATING_JOINT_TAG_PREFIX}_add"

    /** One option of the picker, addressed by the `Joint` and `Side` names. */
    fun jointOption(site: String) = "${RATING_JOINT_TAG_PREFIX}_option_$site"

    /** One picked joint's row. */
    fun jointRow(site: String) = "${RATING_JOINT_TAG_PREFIX}_row_$site"

    /** The level that row states. */
    fun jointLevel(site: String) = "${RATING_JOINT_TAG_PREFIX}_level_$site"

    /** Steps that joint's level down one. */
    fun jointDecrease(site: String) = "${RATING_JOINT_TAG_PREFIX}_decrease_$site"

    /** Steps that joint's level up one. */
    fun jointIncrease(site: String) = "${RATING_JOINT_TAG_PREFIX}_increase_$site"

    /** Takes the joint off the list. */
    fun jointRemove(site: String) = "${RATING_JOINT_TAG_PREFIX}_remove_$site"
}
