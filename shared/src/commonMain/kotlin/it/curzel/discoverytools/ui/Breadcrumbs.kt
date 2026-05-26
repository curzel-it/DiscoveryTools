package it.curzel.discoverytools.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp

data class BreadcrumbStep(
    val label: String,
    val onClick: (() -> Unit)? = null,
)

@Composable
fun Breadcrumbs(
    steps: List<BreadcrumbStep>,
    currentIndex: Int,
    modifier: Modifier = Modifier,
) {
    if (steps.isEmpty()) return
    FlowRow(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        steps.forEachIndexed { index, step ->
            val isCurrent = index == currentIndex
            val isPast = index < currentIndex
            val color = when {
                isCurrent -> MaterialTheme.colorScheme.primary
                isPast -> MaterialTheme.colorScheme.onSurface
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            val onClick = step.onClick?.takeIf { isPast }
            Text(
                text = step.label,
                color = color,
                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                textDecoration = if (onClick != null) TextDecoration.Underline else TextDecoration.None,
                modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
            )
            if (index < steps.lastIndex) {
                Text(
                    text = "›",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
