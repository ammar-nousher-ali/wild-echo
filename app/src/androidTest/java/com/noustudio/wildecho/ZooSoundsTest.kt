package com.noustudio.wildecho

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

    @Test fun quizStartsFromSetupAndRequiresAnswer() {
        compose.onNodeWithText("Play", useUnmergedTree = true).performClick()
        compose.onNodeWithText("Sound Quiz").performClick()
        compose.onNodeWithText("Start Quiz").performScrollTo().performClick()
        compose.onNodeWithText("Next Question").assertIsNotEnabled()
        compose.onNodeWithText("QUESTION 1 OF 10 · ALL · EASY").assertExists()
    }
}
