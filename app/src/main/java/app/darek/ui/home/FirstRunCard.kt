package app.darek.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import app.darek.R
import app.darek.listen.Persona
import app.darek.theme.Spacing

/**
 * Shown while the Persona is not configured, with no way to dismiss it: a stranger who only wants
 * *powiedz coś* still sees where the rest is (phase-3.md section 5).
 */
@Composable
internal fun FirstRunCard(
    persona: Persona,
    onChoose: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(Spacing.base)) {
            Text(
                stringResource(persona.firstRunRes()),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            Button(onClick = onChoose, modifier = Modifier.align(Alignment.End).padding(top = Spacing.tight)) {
                Text(stringResource(R.string.home_first_run_choose))
            }
        }
    }
}

// Two resources, not one with the name as an argument: Polish declines the name (ADR-0016).
private fun Persona.firstRunRes(): Int =
    when (this) {
        Persona.DAREK -> R.string.home_first_run
        Persona.DARIA -> R.string.home_first_run_daria
    }
