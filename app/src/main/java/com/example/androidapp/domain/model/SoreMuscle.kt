package com.example.androidapp.domain.model

/**
 * One muscle a session reported as sore, and how sore (ROADMAP N62).
 *
 * The readiness note ([WorkoutSession.readinessNote]) stays the free-text line for what a list
 * cannot say — "slept badly", "travel day" — and this is the structured fact beside it: "quads high,
 * calves low" is two [Level]s the app can read one at a time later, which one number for the whole
 * body is not.
 *
 * [severity] is a [Level] from N381, the same four words a set's muscle feel, a painful joint and the
 * soreness list all use, so the app keeps one vocabulary for "how much". A muscle that is *not sore*
 * is not on the list at all: absence is the app's "none" (N32), and nothing stores one.
 */
data class SoreMuscle(
    val muscle: MuscleGroup,
    val severity: Level,
)

/**
 * The muscle groups a readiness note may name, in taxonomy order (ROADMAP N62).
 *
 * [MuscleGroup.OTHER] is the "not specified yet" value a custom exercise is created with, so it is
 * not a muscle anybody can be sore *in* — offering it would let "Other, high" be a fact with no
 * subject.
 */
val SORE_MUSCLE_GROUPS: List<MuscleGroup> = MuscleGroup.entries.filter { it != MuscleGroup.OTHER }
