package com.example.androidapp.ui.home

import com.example.androidapp.domain.model.PendingOccurrence
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.LocalDate

/**
 * Which miss home offers, and what travels with it (ROADMAP N399).
 *
 * The card offers **one** workout — the oldest — with a count of the rest, so a week off cannot turn the
 * screen into a backlog. What matters here is that the oldest wins even when the caller's list is not
 * sorted, that the day it was scheduled travels for the subtitle, and that nothing is offered when nothing
 * was missed.
 */
class CatchUpTest {

    @Test
    fun nothingMissed_offersNoCard() {
        assertThat(catchUpFor(emptyList())).isNull()
    }

    @Test
    fun theOldestMiss_isTheOneOffered() {
        val card = catchUpFor(
            listOf(
                miss(slotId = "wed", date = LocalDate.of(2026, 10, 7)),
                miss(slotId = "tue", date = LocalDate.of(2026, 10, 6)),
            ),
        )!!

        assertThat(card.plan.slotId).isEqualTo("tue")
        assertThat(card.plan.missedOn).isEqualTo(LocalDate.of(2026, 10, 6))
    }

    @Test
    fun theRestOfTheWeek_isCounted() {
        val card = catchUpFor(
            listOf(
                miss(slotId = "mon", date = LocalDate.of(2026, 10, 5)),
                miss(slotId = "tue", date = LocalDate.of(2026, 10, 6)),
                miss(slotId = "wed", date = LocalDate.of(2026, 10, 7)),
            ),
        )!!

        assertThat(card.remaining).isEqualTo(2)
    }

    @Test
    fun theOneMiss_isNotCountedAsAnother() {
        // The card is the miss, so "1 more" would be the card itself counted twice.
        val card = catchUpFor(listOf(miss(slotId = "mon", date = LocalDate.of(2026, 10, 5))))!!

        assertThat(card.remaining).isEqualTo(0)
    }

    @Test
    fun theCardCarriesWhatItShows() {
        val card = catchUpFor(listOf(miss(slotId = "mon", date = LocalDate.of(2026, 10, 5))))!!

        assertThat(card.plan.name).isEqualTo("Push")
        assertThat(card.plan.exerciseCount).isEqualTo(4)
        assertThat(card.plan.programName).isEqualTo("Upper/Lower")
    }

    private fun miss(slotId: String, date: LocalDate) = PendingOccurrence(
        slotId = slotId,
        templateId = slotId,
        templateName = "Push",
        weekday = date.dayOfWeek,
        date = date,
        programName = "Upper/Lower",
        exerciseCount = 4,
    )
}
