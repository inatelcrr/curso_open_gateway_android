package br.inatel.ogwcursoandroid.ui

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import br.inatel.ogwcursoandroid.R
import br.inatel.ogwcursoandroid.ui.home.HomeScreen
import br.inatel.ogwcursoandroid.ui.navigation.AppNavSuite
import br.inatel.ogwcursoandroid.ui.navigation.HomeNavKey
import br.inatel.ogwcursoandroid.ui.navigation.ProfileDetailPaneDestination
import br.inatel.ogwcursoandroid.ui.navigation.ProfileNavKey
import br.inatel.ogwcursoandroid.ui.navigation.RideNavKey
import br.inatel.ogwcursoandroid.ui.profile.ProfileScreen
import br.inatel.ogwcursoandroid.ui.ride.RidesScreen
import kotlin.collections.listOf
import kotlin.collections.removeLastOrNull

@Composable
fun MainApp() {
    val modifier = Modifier.fillMaxSize()
    MainNavigation(modifier)
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun MainNavigation(
    modifier: Modifier,
) {
    val backStack = rememberNavBackStack(HomeNavKey)

    AppNavSuite(
        modifier = modifier,
        backStack = backStack,
    ) {
        NavDisplay(
            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
            backStack = backStack,
            sceneStrategies = listOf(rememberListDetailSceneStrategy()),
            onBack = { backStack.removeLastOrNull() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = { backStackKey ->
                when (backStackKey) {
                    is HomeNavKey -> NavEntry(backStackKey) {
                        HomeScreen(
                            onUserInfoClick = { backStack.add(ProfileNavKey(ProfileDetailPaneDestination.UserInfo)) },
                            onUserRegistrationClick = { backStack.add(ProfileNavKey(ProfileDetailPaneDestination.UserRegistration)) },
                            onRidesClick = { backStack.add(RideNavKey) }
                        )
                    }

                    is RideNavKey -> NavEntry(backStackKey) {
                        RidesScreen()
                    }

                    is ProfileNavKey -> NavEntry(backStackKey) {
                        ProfileScreen(initialDestination = backStackKey.destination)
                    }

                    else -> NavEntry(backStackKey) {
                        Text(stringResource(R.string.str_unknown_destination, backStackKey))
                    }
                }
            },
        )
    }
}
