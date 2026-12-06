package com.example.nfab.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.nfab.RetrofitClient.friendsApi
import com.example.nfab.api.FriendResponse
import java.time.LocalDate
import java.time.MonthDay
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit
import java.util.Locale

private data class FriendBirthdayItem(
    val friend: FriendResponse,
    val thisYearBirthday: LocalDate,
    val daysUntilNext: Long,
    val isUpcomingThisYear: Boolean,
    val ageThisYear: Int
)

private fun parseFriendBirthdays(
    friends: List<FriendResponse>,
    today: LocalDate = LocalDate.now()
): Pair<List<FriendBirthdayItem>, List<FriendBirthdayItem>> {
    val parsed = friends.mapNotNull { friend ->
        try {
            val birth = LocalDate.parse(friend.date_of_birth)
            val thisYear = try {
                MonthDay.of(birth.month, birth.dayOfMonth).atYear(today.year)
            } catch (_: Exception) {
                LocalDate.of(today.year, 2, 28)
            }
            val isUpcoming = !thisYear.isBefore(today)
            val nextOccasion = if (isUpcoming) thisYear else thisYear.plusYears(1)
            val daysUntil = ChronoUnit.DAYS.between(today, nextOccasion)
            val ageThisYear = (thisYear.year - birth.year).coerceAtLeast(0)

            FriendBirthdayItem(
                friend = friend,
                thisYearBirthday = thisYear,
                daysUntilNext = daysUntil,
                isUpcomingThisYear = isUpcoming,
                ageThisYear = ageThisYear
            )
        } catch (_: DateTimeParseException) {
            null
        }
    }

    val upcoming = parsed
        .filter { it.isUpcomingThisYear }
        .sortedBy { it.daysUntilNext }

    val past = parsed
        .filter { !it.isUpcomingThisYear }
        .sortedByDescending { it.thisYearBirthday }

    return upcoming to past
}

@Composable
fun BirthdaysScreen(
    modifier: Modifier = Modifier,
    onNavigateToAddFriend: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
    onFriendClick: (Int) -> Unit = {}
) {
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var upcomingList by remember { mutableStateOf<List<FriendBirthdayItem>>(emptyList()) }
    var pastList by remember { mutableStateOf<List<FriendBirthdayItem>>(emptyList()) }
    var reloadTrigger by remember { mutableIntStateOf(0) }

    val formatter = remember {
        DateTimeFormatter.ofPattern("d MMMM", Locale.FRENCH)
    }

    LaunchedEffect(reloadTrigger) {
        isLoading = true
        errorMessage = null
        try {
            val friends = friendsApi.getFriends()
            val (upcoming, past) = parseFriendBirthdays(friends)
            upcomingList = upcoming
            pastList = past
        } catch (e: Exception) {
            errorMessage = "Impossible de charger les anniversaires : ${e.localizedMessage ?: "erreur réseau"}"
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Anniversaires",
                style = MaterialTheme.typography.headlineMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { reloadTrigger++ }) {
                    Text("Actualiser")
                }
                Button(onClick = onNavigateToAddFriend) {
                    Text("+ Ami")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            errorMessage != null -> {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            upcomingList.isEmpty() && pastList.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Aucun anniversaire enregistré pour le moment.")
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (upcomingList.isNotEmpty()) {
                        item {
                            Text(
                                text = "À venir",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                            )
                        }
                        items(upcomingList, key = { "upcoming_${it.friend.id}" }) { item ->
                            BirthdayCard(
                                item = item,
                                formattedDate = item.thisYearBirthday.format(formatter),
                                onClick = { onFriendClick(item.friend.id) }
                            )
                        }
                    }

                    if (pastList.isNotEmpty()) {
                        item {
                            Text(
                                text = "Déjà passés cette année",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 12.dp, bottom = 2.dp)
                            )
                        }
                        items(pastList, key = { "past_${it.friend.id}" }) { item ->
                            BirthdayCard(
                                item = item,
                                formattedDate = item.thisYearBirthday.format(formatter),
                                onClick = { onFriendClick(item.friend.id) }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = onNavigateBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Retour")
        }
    }
}

@Composable
private fun BirthdayCard(
    item: FriendBirthdayItem,
    formattedDate: String,
    onClick: () -> Unit
) {
    val badgeText = when {
        !item.isUpcomingThisYear -> "Passé"
        item.daysUntilNext == 0L -> "Aujourd'hui !"
        item.daysUntilNext == 1L -> "Demain"
        else -> "Dans ${item.daysUntilNext} j"
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${item.friend.firstname} ${item.friend.lastname}",
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "${item.ageThisYear} ans",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            AssistChip(
                onClick = {},
                enabled = false,
                label = { Text(badgeText) }
            )
        }
    }
}