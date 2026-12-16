/*
 * Fichier : Rows.kt
 * Couche : présentation (lignes de liste réutilisables : événement du planning, tâche).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.planora.app.R
import com.planora.app.data.local.entity.CourseEntity
import com.planora.app.data.local.entity.TaskEntity
import com.planora.app.domain.EventKind
import com.planora.app.domain.ScheduleEvent
import com.planora.app.ui.theme.PlanoraColors
import java.time.LocalDate

/**
 * Ligne d'un événement du planning : heure, barre de couleur, titre et type.
 * Si l'événement est en conflit, une pastille rouge (annoncée par TalkBack) apparaît à droite ;
 * le détail du conflit est expliqué dans la carte de conflits au-dessus de la liste.
 */
@Composable
fun EventRow(
    event: ScheduleEvent,
    inConflict: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = event.displayColor()
    PlanoraCard(modifier = modifier, onClick = onClick) {
        Row(Modifier.height(IntrinsicSize.Min).padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.width(72.dp)) {
                Text(formatTime(event.start), style = MaterialTheme.typography.labelLarge)
                if (event.kind != EventKind.DEADLINE) {
                    Text(
                        formatTime(event.end),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Box(
                Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
            HSpace(12)
            Column(Modifier.weight(1f)) {
                Text(event.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val details = listOf(event.kind.label(), event.subtitle).filter { it.isNotBlank() }.joinToString(" · ")
                Text(
                    details,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (inConflict) {
                val description = stringResource(R.string.cd_conflict)
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(PlanoraColors.current.conflict)
                        .semantics { contentDescription = description }
                )
            } else {
                Icon(event.kind.icon(), contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
        }
    }
}

/**
 * Ligne d'une tâche : case à cocher, titre, cours, échéance relative et priorité.
 * Une tâche en retard affiche son échéance en rouge.
 */
@Composable
fun TaskRow(
    task: TaskEntity,
    course: CourseEntity?,
    today: LocalDate,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PlanoraCard(modifier = modifier, onClick = onClick) {
        Row(Modifier.padding(start = 4.dp, end = 12.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = task.isCompleted, onCheckedChange = onToggle)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.titleSmall,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                    color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(task.type.icon(), contentDescription = task.type.label(), modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    HSpace(4)
                    if (course != null) {
                        ColorDot(Color(course.colorArgb), size = 8)
                        HSpace(4)
                        Text(
                            course.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        HSpace(8)
                    }
                    val overdue = !task.isCompleted && task.dueDate.isBefore(today)
                    Text(
                        relativeDue(task.dueDate, today),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (overdue) FontWeight.SemiBold else null,
                        color = if (overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (task.imagePath != null) {
                        HSpace(6)
                        Icon(Icons.Outlined.Image, contentDescription = stringResource(R.string.cd_has_photo),
                            modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (!task.isCompleted) PriorityBadge(task.priority)
        }
    }
}

/** Barre de progression horizontale simple, avec coins arrondis. */
@Composable
fun ProgressBar(progress: Float, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(4.dp))
                .background(color)
        )
    }
}
