package com.pdm.dailydev.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pdm.dailydev.ui.theme.DailyDevColors

/**
 * Bloco de código da questão (RF06): fonte monoespaçada e sem quebra de linha automática,
 * para a indentação ficar como foi escrita. Linhas longas rolam para o lado.
 */
@Composable
fun TrechoCodigoCard(
    codigo: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Trecho de código: $codigo" },
        color = DailyDevColors.Background,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, DailyDevColors.BorderDefault)
    ) {
        Text(
            text = codigo,
            color = DailyDevColors.TextPrimary,
            fontFamily = FontFamily.Monospace,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            softWrap = false,
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
        )
    }
}
