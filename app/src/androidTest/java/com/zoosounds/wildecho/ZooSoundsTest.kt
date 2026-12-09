package com.zoosounds.wildecho

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class ZooSoundsTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun soundSearchOpensMatchingPlayer() {
        compose.onNode(hasSetTextAction()).performTextInput("Moo")
        compose.onNodeWithText("Cow").assertIsDisplayed().performClick()
        compose.onNodeWithText("Meadow Friend").assertIsDisplayed()
        compose.onNodeWithContentDescription("Play sound").performClick()
        compose.onNodeWithContentDescription("Pause sound").assertExists()
    }

    @Test fun quizRequiresAnswerAndAdvances() {
        compose.onNodeWithText("Quiz", useUnmergedTree = true).performClick()
        compose.onNodeWithText("Next Question").assertIsNotEnabled()
        compose.onNodeWithText("Lion").performClick()
        compose.onNodeWithText("Score: 1/10").assertIsDisplayed()
        compose.onNodeWithText("Next Question").performScrollTo().performClick()
        compose.onNodeWithText("QUESTION 2 OF 10").assertExists()
        compose.onNodeWithText("Next Question").assertIsNotEnabled()
    }
}
