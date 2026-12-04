package com.kiri.feature.home.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.kiri.domain.home.repository.DailyQuestion
import com.kiri.domain.home.repository.FamilyHome
import com.kiri.feature.home.model.HomeUiEvent
import com.kiri.feature.home.model.HomeUiState
import com.kiri.uikit.KiriTheme
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeQuestionDrawTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun drawShowsActualQuestionAndOpensExistingAnswerFlow() {
        val date = LocalDate.of(2026, 12, 4)
        val question = DailyQuestion("question-1", date, "요즘 가족과 해보고 싶은 일은?")
        val home = FamilyHome(
            date = date,
            currentUserId = "me",
            familyName = "끼리네",
            members = emptyList(),
            question = question,
            answers = emptyMap(),
            pokedMemberIds = emptySet(),
            mission = null,
        )
        val events = mutableListOf<HomeUiEvent>()

        compose.setContent {
            KiriTheme { HomeScreen(HomeUiState(loading = false, home = home), { events.add(it) }) }
        }

        compose.onNodeWithTag("home_draw_question").performScrollTo().performClick()
        compose.onNodeWithTag("home_question_draw_result").assertIsDisplayed()
        compose.onNodeWithText(question.text).assertIsDisplayed()
        compose.onNodeWithTag("home_draw_answer").performScrollTo().performClick()

        compose.runOnIdle { assertEquals(listOf(HomeUiEvent.AnswerEditClicked), events) }
        compose.onNodeWithText("뽑은 카드 보기").performScrollTo().assertIsDisplayed()
    }
}
