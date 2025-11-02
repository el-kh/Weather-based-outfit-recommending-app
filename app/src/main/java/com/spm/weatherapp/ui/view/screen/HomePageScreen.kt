package com.spm.weatherapp.ui.view.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.spm.weatherapp.viewmodel.HomeViewModel
import com.spm.weatherapp.viewmodel.UserState
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomePageScreen(
    homeViewModel: HomeViewModel = koinViewModel(),
    onLogout: () -> Unit, onAccountClick: () -> Unit
) {
    val userState by homeViewModel.userState.collectAsStateWithLifecycle()

    when (val s = userState) {
        UserState.Failed -> {}
        UserState.Loading -> {}
        is UserState.Success -> {
            HomePageContent(
                name = s.user.name,
                username = s.user.userName,
                id = s.user.id,
                password = s.user.passwordHash,
                onAccountClick = onAccountClick,
                onLogout = onLogout
            )

        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePageContent(
    onAccountClick: () -> Unit,
    onLogout: () -> Unit,
    name: String?,
    username: String?,
    id: Long,
    password: String?
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Home") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color("#EFEEE6".toColorInt()),
//                    scrolledContainerColor = ,
//                    navigationIconContentColor = Color("#EFBBE6".toColorInt()),
//                    titleContentColor = Color.DarkGray,
                    actionIconContentColor = Color("#EFBBE6".toColorInt()),
                )
            )

        },
        containerColor = Color("#EFEEE6".toColorInt())
    ) { contentPadding ->
        Column(
            modifier = Modifier.padding(contentPadding).padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(text = "Username: $username")
                Text(text = "Name: $name")
                Text(text = "ID: $id")

            }
            OutlinedButton(
                onClick = onLogout
            ) {
                Text(text = "Sign out")
            }
        }
    }
}


//users.id, users.email, users.name, users.password_hash, users.is_active, users.created_at