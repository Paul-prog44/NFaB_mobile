package com.example.nfab.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.nfab.SessionManager
import com.example.nfab.ui.theme.NFaBTheme
import com.example.nfab.ui.theme.components.AppLogo

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onLogout: () -> Unit = { SessionManager.logout()},
    onNavigateToAddFriend: () -> Unit = {},
    onNavigateToBirthdays:() -> Unit = {}


) {
    val session by SessionManager.session.collectAsState() //ecoute le changement de state
    val firstname = session?.user?.firstname ?: "Ami"

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AppLogo(size = 150)

        Text(
            text = "Bonjour $firstname !",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Tes prochains anniversaires apparaîtront ici.",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onNavigateToBirthdays,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Voir les anniversaires")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onNavigateToAddFriend,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ajouter un ami !")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Se déconnecter")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    NFaBTheme {
        HomeScreen()
    }
}