package br.inatel.ogwcursoandroid.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CarRental
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import br.inatel.ogwcursoandroid.R
import br.inatel.ogwcursoandroid.ui.navigation.TopLevelDestination.Companion.isTopLevel
import kotlinx.serialization.Serializable

@Serializable
data object HomeNavKey : NavKey

@Serializable
data object RideNavKey : NavKey

@Serializable
data class ProfileNavKey(val destination: ProfileDetailPaneDestination? = null) : NavKey

@Serializable
enum class ProfileDetailPaneDestination {
    UserInfo,
    UserRegistration
}

enum class TopLevelDestination(
    val navKey: NavKey,
    @param:StringRes val label: Int,
    val imageVector: ImageVector,
) {
    Home(
        navKey = HomeNavKey,
        label = R.string.home,
        imageVector = Icons.Outlined.Home,
    ),
    Ride(
        navKey = RideNavKey,
        label = R.string.ride,
        imageVector = Icons.Outlined.CarRental,
    ),
    Profile(
        navKey = ProfileNavKey(),
        label = R.string.profile,
        imageVector = Icons.Outlined.AccountCircle,
    )

    ;

    companion object {
        val START_DESTINATION = Home

        fun NavKey.isTopLevel(): Boolean {
            return TopLevelDestination.entries.any { it.navKey::class == this::class }
        }
    }
}

private fun calculateNavigationLayoutType(
    navKey: NavKey?,
    defaultLayoutType: NavigationSuiteType,
): NavigationSuiteType {
    return when {
        navKey == null -> defaultLayoutType
        navKey.isTopLevel() -> defaultLayoutType
        else -> defaultLayoutType
    }
}

@Composable
fun AppNavSuite(
    backStack: MutableList<NavKey>,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val currentNavKey = backStack.lastOrNull()
    val currentTopLevelDestination = backStack
        .mapNotNull { key ->
            TopLevelDestination.entries.find { it.navKey::class == key::class }
        }
        .lastOrNull() ?: TopLevelDestination.START_DESTINATION

    val defaultLayoutType = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(
        currentWindowAdaptiveInfo(),
    )
    val layoutType = calculateNavigationLayoutType(
        currentNavKey,
        defaultLayoutType
    )

    NavigationSuiteScaffold(
        modifier = modifier,
        layoutType = layoutType,
        navigationSuiteItems = {
            TopLevelDestination.entries.forEach {
                val isSelected = it == currentTopLevelDestination
                item(
                    selected = isSelected,
                    onClick = {
                        if (!isSelected) {
                            backStack.add(it.navKey)
                        }
                    },
                    icon = {
                            Icon(
                                imageVector = it.imageVector,
                                contentDescription = stringResource(it.label),
                            )
                    },
                    label = {
                        Text(text = stringResource(it.label))
                    },
                    alwaysShowLabel = false,
                )
            }
        },
    ) {
        content()
    }
}