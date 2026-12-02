package com.esgi.a4alandroidgroupe16.ui.review

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.esgi.a4alandroidgroupe16.R

private data class DemoCard(val front: Int, val back: Int)

private val demoCards = listOf(
    DemoCard(R.string.demo_first_front, R.string.demo_first_back),
    DemoCard(R.string.demo_second_front, R.string.demo_second_back)
)

@Composable
fun DemoReviewScreen(onFinish: () -> Unit) {
    var cardIndex by rememberSaveable { mutableIntStateOf(0) }
    var showBack by rememberSaveable { mutableStateOf(false) }
    val card = demoCards[cardIndex]
    val isLastCard = cardIndex == demoCards.lastIndex

    Column(
        // rememberScrollState pour garder le même défilement lorsque la carte se retourne
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.demo_review_title),
            style = MaterialTheme.typography.headlineMedium
        )
        Text(stringResource(R.string.review_progress, cardIndex + 1, demoCards.size))
        Card(
            onClick = { showBack = !showBack },
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(min = 220.dp).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
            ) {
                Text(
                    text = stringResource(if (showBack) R.string.review_back else R.string.review_front),
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = stringResource(if (showBack) card.back else card.front),
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }
        Text(stringResource(R.string.review_flip_hint))
        Button(
            onClick = {
                if (isLastCard) {
                    onFinish()
                } else {
                    cardIndex++
                    showBack = false
                }
            },
            enabled = showBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(if (isLastCard) R.string.finish_review else R.string.next_card))
        }
    }
}
