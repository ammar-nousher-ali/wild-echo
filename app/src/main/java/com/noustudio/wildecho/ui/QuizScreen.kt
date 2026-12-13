package com.noustudio.wildecho.ui

import com.noustudio.wildecho.audio.SoundEngine
import com.noustudio.wildecho.data.Animal
import com.noustudio.wildecho.data.QuizDifficulty
import com.noustudio.wildecho.data.QuizHabitat
import com.noustudio.wildecho.data.QuizMode
import com.noustudio.wildecho.data.QuizQuestion
import com.noustudio.wildecho.data.generateQuizQuestions
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun QuizScreen(
    audio: SoundEngine,
    onQuizCompleted: (score: Int, total: Int, mode: QuizMode, difficulty: QuizDifficulty) -> Unit = { _, _, _, _ -> },
    close: () -> Unit,
) {
    var modeName by rememberSaveable { mutableStateOf(QuizMode.GUESS_ANIMAL.name) }
    var difficultyName by rememberSaveable { mutableStateOf(QuizDifficulty.EASY.name) }
    var habitatName by rememberSaveable { mutableStateOf(QuizHabitat.ALL.name) }

    val mode = QuizMode.valueOf(modeName)
    val difficulty = QuizDifficulty.valueOf(difficultyName)
    val habitat = QuizHabitat.valueOf(habitatName)

    var started by rememberSaveable { mutableStateOf(false) }
    var sessionId by rememberSaveable { mutableIntStateOf(0) }
    var questionIndex by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var selectedAnswer by rememberSaveable { mutableStateOf<String?>(null) }
    var finished by rememberSaveable { mutableStateOf(false) }

    val questions = remember(sessionId, mode, difficulty, habitat) {
        generateQuizQuestions(mode = mode, difficulty = difficulty, habitat = habitat)
    }

    fun startNewSession() {
        audio.stop()
        sessionId++
        questionIndex = 0
        score = 0
        selectedAnswer = null
        finished = false
        started = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp),
    ) {
        QuizTopBar(
            started = started,
            score = score,
            total = questions.size,
            onBack = {
                audio.stop()
                if (started) {
                    started = false
                    finished = false
                } else {
                    close()
                }
            },
            onClose = {
                audio.stop()
                close()
            },
        )

        when {
            !started -> QuizSetupView(
                mode = mode,
                difficulty = difficulty,
                habitat = habitat,
                onSelectMode = { modeName = it.name },
                onSelectDifficulty = { difficultyName = it.name },
                onSelectHabitat = { habitatName = it.name },
                onStart = ::startNewSession,
            )

            finished -> QuizResultsView(
                score = score,
                total = questions.size,
                mode = mode,
                onPlayAgain = ::startNewSession,
                onChangeSettings = {
                    audio.stop()
                    started = false
                    finished = false
                },
                onClose = close,
            )

            questions.isNotEmpty() -> {
                val current = questions[questionIndex.coerceIn(0, questions.lastIndex)]
                val total = questions.size

                LinearProgressIndicator(
                    progress = { (questionIndex + 1).toFloat() / total.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .height(5.dp)
                        .clip(CircleShape),
                    trackColor = Color(0xFFE5E9DC),
                )

                Text(
                    text = "QUESTION ${questionIndex + 1} OF $total · ${habitat.label.uppercase()} · ${difficulty.label.uppercase()}",
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 18.dp),
                    color = Forest,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp,
                )

                val onAnswer: (Animal) -> Unit = { chosen ->
                    if (selectedAnswer == null) {
                        selectedAnswer = chosen.name
                        if (chosen.name == current.target.name) {
                            score++
                        }
                        audio.stop()
                    }
                }

                if (mode == QuizMode.GUESS_ANIMAL) {
                    GuessAnimalQuestion(
                        question = current,
                        audio = audio,
                        selectedAnswer = selectedAnswer,
                        onAnswer = onAnswer,
                    )
                } else {
                    FindVoiceQuestion(
                        question = current,
                        audio = audio,
                        selectedAnswer = selectedAnswer,
                        onAnswer = onAnswer,
                    )
                }

                FeedbackLine(
                    target = current.target,
                    selectedAnswer = selectedAnswer,
                )

                Button(
                    onClick = {
                        audio.stop()
                        if (questionIndex >= total - 1) {
                            finished = true
                            onQuizCompleted(score, total, mode, difficulty)
                        } else {
                            questionIndex++
                            selectedAnswer = null
                        }
                    },
                    enabled = selectedAnswer != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 24.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(17.dp),
                ) {
                    Text(
                        text = if (questionIndex >= total - 1) "See Results" else "Next Question",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun QuizTopBar(
    started: Boolean,
    score: Int,
    total: Int,
    onBack: () -> Unit,
    onClose: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Leave quiz")
        }
        Text(
            text = "Quiz Mode",
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
        )
        if (started) {
            Surface(color = Color(0xFFE8EFD9), shape = CircleShape) {
                Text(
                    text = "Score: $score/$total",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    color = Forest,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                )
            }
        }
        IconButton(onClick = onClose) {
            Icon(Icons.Rounded.Close, contentDescription = "Close quiz")
        }
    }
}

@Composable
private fun QuizSetupView(
    mode: QuizMode,
    difficulty: QuizDifficulty,
    habitat: QuizHabitat,
    onSelectMode: (QuizMode) -> Unit,
    onSelectDifficulty: (QuizDifficulty) -> Unit,
    onSelectHabitat: (QuizHabitat) -> Unit,
    onStart: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Heading(
            title = "Ready to listen?",
            subtitle = "Pick your game mode, difficulty, and habitat.",
            modifier = Modifier.padding(top = 12.dp, bottom = 22.dp),
        )

        SectionLabel("GAME MODE")
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            QuizMode.entries.forEach { option ->
                val isSelected = mode == option
                Card(
                    onClick = { onSelectMode(option) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) Forest else Color(0xFFE1E3D8),
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFFE4EFDE) else Color(0xFFF6F4EA),
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(option.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Ink)
                            Text(option.subtitle, fontSize = 13.sp, color = Muted, modifier = Modifier.padding(top = 2.dp))
                        }
                        if (isSelected) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = Forest)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        SectionLabel("DIFFICULTY")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            QuizDifficulty.entries.forEach { option ->
                val isSelected = difficulty == option
                Card(
                    onClick = { onSelectDifficulty(option) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) Forest else Color(0xFFE1E3D8),
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFFE4EFDE) else Color(0xFFF6F4EA),
                    ),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(option.label, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Ink)
                        Text(option.detail, fontSize = 12.sp, lineHeight = 16.sp, color = Muted, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        SectionLabel("HABITAT")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QuizHabitat.entries.forEach { option ->
                val isSelected = habitat == option
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectHabitat(option) },
                    label = { Text(option.label, modifier = Modifier.padding(horizontal = 8.dp)) },
                    modifier = Modifier.heightIn(min = 48.dp),
                    shape = RoundedCornerShape(24.dp),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = Color(0xFFE1E3D8),
                    ),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Forest,
                        selectedLabelColor = Color.White,
                        containerColor = Cream,
                    ),
                )
            }
        }

        Button(
            onClick = onStart,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 28.dp, bottom = 24.dp)
                .height(56.dp),
            shape = RoundedCornerShape(17.dp),
        ) {
            Text("Start Quiz", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.width(10.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = Forest,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun GuessAnimalQuestion(
    question: QuizQuestion,
    audio: SoundEngine,
    selectedAnswer: String?,
    onAnswer: (Animal) -> Unit,
) {
    val target = question.target
    val isPlayingTarget = audio.current == target.name && audio.playing

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Guess the Sound",
            modifier = Modifier.padding(top = 8.dp),
            fontFamily = FontFamily.Serif,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Listen closely. Who do you hear?",
            modifier = Modifier.padding(top = 6.dp),
            fontSize = 14.sp,
            color = Muted,
        )
        FilledIconButton(
            onClick = { audio.toggle(target) },
            modifier = Modifier
                .padding(top = 20.dp)
                .size(86.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = Color(0xFFF6D05A),
                contentColor = Ink,
            ),
        ) {
            Icon(
                imageVector = if (isPlayingTarget) Icons.Rounded.Pause else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "Play mystery animal sound",
                modifier = Modifier.size(37.dp),
            )
        }
        Waveform(
            playing = isPlayingTarget,
            modifier = Modifier
                .padding(top = 12.dp, bottom = 18.dp)
                .width(110.dp)
                .height(25.dp),
        )

        question.options.chunked(2).forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                row.forEach { animal ->
                    val isCorrect = selectedAnswer != null && animal.name == target.name
                    val isWrong = selectedAnswer == animal.name && !isCorrect
                    Card(
                        onClick = { onAnswer(animal) },
                        modifier = Modifier
                            .weight(1f)
                            .semantics { selected = selectedAnswer == animal.name },
                        shape = RoundedCornerShape(21.dp),
                        border = BorderStroke(
                            width = if (isCorrect || isWrong) 2.dp else 1.dp,
                            color = when {
                                isCorrect -> Forest
                                isWrong -> Color(0xFFC55E3B)
                                else -> Color(0xFFE5E5D9)
                            },
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                isCorrect -> Color(0xFFE4EFDE)
                                isWrong -> Color(0xFFFBE7DC)
                                else -> Color(0xFFF6F4EA)
                            },
                        ),
                    ) {
                        Box(Modifier.fillMaxWidth()) {
                            AnimalArt(
                                name = animal.name,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(116.dp)
                                    .padding(top = 8.dp),
                            )
                            if (isCorrect || isWrong) {
                                Icon(
                                    imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                    contentDescription = if (isCorrect) "Correct answer" else "Incorrect answer",
                                    tint = if (isCorrect) Forest else Color(0xFFC55E3B),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(9.dp)
                                        .size(22.dp),
                                )
                            }
                        }
                        Text(
                            text = animal.name,
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FindVoiceQuestion(
    question: QuizQuestion,
    audio: SoundEngine,
    selectedAnswer: String?,
    onAnswer: (Animal) -> Unit,
) {
    val target = question.target

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Find the Voice",
            modifier = Modifier.padding(top = 8.dp),
            fontFamily = FontFamily.Serif,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Play each sound and pick the ${target.name}'s voice.",
            modifier = Modifier.padding(top = 6.dp, bottom = 14.dp),
            fontSize = 14.sp,
            color = Muted,
            textAlign = TextAlign.Center,
        )

        Box(
            modifier = Modifier
                .size(168.dp)
                .background(target.color, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            AnimalArt(name = target.name, modifier = Modifier.size(152.dp))
        }
        Text(
            text = target.name,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Ink,
            modifier = Modifier.padding(top = 10.dp, bottom = 16.dp),
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            question.options.forEachIndexed { index, option ->
                val isCorrect = selectedAnswer != null && option.name == target.name
                val isWrong = selectedAnswer == option.name && !isCorrect
                val isPlayingOption = audio.current == option.name && audio.playing

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(
                        width = if (isCorrect || isWrong) 2.dp else 1.dp,
                        color = when {
                            isCorrect -> Forest
                            isWrong -> Color(0xFFC55E3B)
                            else -> Color(0xFFE5E5D9)
                        },
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            isCorrect -> Color(0xFFE4EFDE)
                            isWrong -> Color(0xFFFBE7DC)
                            else -> Color(0xFFF6F4EA)
                        },
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilledIconButton(
                            onClick = { audio.toggle(option) },
                            modifier = Modifier.size(48.dp),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = if (isPlayingOption) Forest else Color(0xFFF6D05A),
                                contentColor = if (isPlayingOption) Color.White else Ink,
                            ),
                        ) {
                            Icon(
                                imageVector = if (isPlayingOption) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play sound ${index + 1}",
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 12.dp),
                        ) {
                            Text(
                                text = "Sound ${index + 1}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Ink,
                            )
                            Text(
                                text = if (selectedAnswer != null) {
                                    "${option.name} · ${option.sound}"
                                } else if (isPlayingOption) {
                                    "Playing…"
                                } else {
                                    "Tap play to listen"
                                },
                                fontSize = 12.sp,
                                color = Muted,
                            )
                        }

                        if (selectedAnswer == null) {
                            FilledTonalButton(
                                onClick = { onAnswer(option) },
                                modifier = Modifier.heightIn(min = 44.dp),
                            ) {
                                Text("Pick", fontWeight = FontWeight.Bold)
                            }
                        } else if (isCorrect || isWrong) {
                            Icon(
                                imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                contentDescription = if (isCorrect) "Correct answer" else "Incorrect answer",
                                tint = if (isCorrect) Forest else Color(0xFFC55E3B),
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedbackLine(
    target: Animal,
    selectedAnswer: String?,
) {
    val message = when {
        selectedAnswer == null -> "Make your guess to continue"
        selectedAnswer == target.name -> "That's right! It's the ${target.name.lowercase()}."
        else -> "It's the ${target.name.lowercase()}! Listen for the ${target.sound.lowercase()}."
    }
    Text(
        text = message,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        textAlign = TextAlign.Center,
        color = if (selectedAnswer == null) Muted else Forest,
        fontSize = 13.sp,
    )
}

@Composable
private fun QuizResultsView(
    score: Int,
    total: Int,
    mode: QuizMode,
    onPlayAgain: () -> Unit,
    onChangeSettings: () -> Unit,
    onClose: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 44.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Rounded.EmojiEvents,
            contentDescription = null,
            tint = Color(0xFFE2AD39),
            modifier = Modifier.size(90.dp),
        )
        Text(
            text = if (score == total) "Eagle Ears!" else "Wildly well done!",
            fontSize = 30.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 18.dp),
        )
        Text(
            text = "You matched $score of $total animal sounds.",
            modifier = Modifier.padding(top = 12.dp, bottom = 12.dp),
            color = Muted,
        )
        if (score == total || mode == QuizMode.FIND_VOICE) {
            Surface(
                color = Color(0xFFE8EFD9),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(bottom = 20.dp),
            ) {
                Text(
                    text = if (score == total) {
                        "Perfect score! Check your Safari Sticker Book."
                    } else {
                        "Voice Detective progress saved to your Sticker Book!"
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    color = Forest,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Button(
            onClick = onPlayAgain,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(17.dp),
        ) {
            Text("Play again", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onChangeSettings,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(17.dp),
        ) {
            Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Change mode or habitat")
        }
        TextButton(
            onClick = onClose,
            modifier = Modifier
                .padding(top = 6.dp)
                .heightIn(min = 48.dp),
        ) {
            Text("Back to exploring")
        }
    }
}
