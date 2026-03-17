package org.example.iosbug

import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SharedTransitionScope.OverlayClip
import androidx.compose.animation.SharedTransitionScope.PlaceholderSize.Companion.ContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.Modifier.Companion
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import com.tunjid.treenav.Node
import com.tunjid.treenav.StackNav
import com.tunjid.treenav.compose.Defaults
import com.tunjid.treenav.compose.MinConstraintBoxScope
import com.tunjid.treenav.compose.MovableSharedElementHostState
import com.tunjid.treenav.compose.MultiPaneDisplay
import com.tunjid.treenav.compose.MultiPaneDisplayState
import com.tunjid.treenav.compose.PaneScope
import com.tunjid.treenav.compose.multiPaneDisplayBackstack
import com.tunjid.treenav.compose.panedecorators.PaneDecorator
import com.tunjid.treenav.compose.threepane.ThreePane
import com.tunjid.treenav.compose.threepane.panedecorators.threePaneAdaptiveDecorator
import com.tunjid.treenav.compose.threepane.panedecorators.threePaneMovableSharedElementDecorator
import com.tunjid.treenav.compose.threepane.rememberPaneSharedTransitionScope
import com.tunjid.treenav.compose.threepane.threePaneEntry
import com.tunjid.treenav.pop
import com.tunjid.treenav.requireCurrent
import org.example.iosbug.AppState.Companion.rememberMultiPaneDisplayState

@Composable
@Preview
fun App() {
    MaterialTheme {


        val appState = remember { AppState() }
        SharedTransitionLayout(Modifier.fillMaxSize()) {
            val density = LocalDensity.current
            val movableSharedElementHostState = remember {
                MovableSharedElementHostState<ThreePane, SampleDestination>(
                    sharedTransitionScope = this,
                )
            }
            val windowWidth = rememberUpdatedState(
                with(density) {
                    LocalWindowInfo.current.containerSize.width.toDp()
                },
            )
            val saveableStateHolderNavEntryDecorator =
                rememberSaveableStateHolderNavEntryDecorator<SampleDestination>()

            val displayState = appState.rememberMultiPaneDisplayState(
                sharedTransitionScope = this,
                paneDecorators = remember {
                    listOf(
                        threePaneAdaptiveDecorator(
                            secondaryPaneBreakPoint = mutableStateOf(
                                800.dp,
                            ),
                            tertiaryPaneBreakPoint = mutableStateOf(
                                1200.dp,
                            ),
                            windowWidthState = windowWidth,
                        ),
                        threePaneMovableSharedElementDecorator(
                            movableSharedElementHostState = movableSharedElementHostState,
                        ),
                    )
                },
                navEntryDecorators = remember {
                    listOf(
                        saveableStateHolderNavEntryDecorator,
                    )
                },
            )

            MultiPaneDisplay(
                state = displayState,
                modifier = Modifier
                    .fillMaxSize(),
            ) {
                Destination(ThreePane.Primary)
            }
        }

    }
}

@Stable
class AppState {

    private val navigationState = mutableStateOf(
        StackNav(
            name = "Demo",
            children = listOf(SampleDestination.Start),
        ),
    )

    val currentNavigation by navigationState


    companion object {
        @Composable
        fun AppState.rememberMultiPaneDisplayState(
            sharedTransitionScope: SharedTransitionScope,
            paneDecorators: List<PaneDecorator<StackNav, SampleDestination, ThreePane>>,
            navEntryDecorators: List<NavEntryDecorator<SampleDestination>>,
        ): MultiPaneDisplayState<StackNav, SampleDestination, ThreePane> {
            val displayState = remember {
                MultiPaneDisplayState(
                    panes = ThreePane.entries.toList(),
                    navigationState = navigationState,
                    backStackTransform = StackNav::multiPaneDisplayBackstack,
                    destinationTransform = StackNav::requireCurrent,
                    popTransform = StackNav::pop,
                    onPopped = { poppedNavigationState ->
                        navigationState.value = poppedNavigationState
                    },
                    entryProvider = { destination ->
                        with(sharedTransitionScope) {
                            threePaneEntry<SampleDestination> {
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                ) {
                                    val paneSharedTransitionScope =  rememberPaneSharedTransitionScope(
                                        sharedTransitionScope = sharedTransitionScope
                                    )
                                    paneSharedTransitionScope.PaneSharedElement(
                                        sharedContentState = rememberSharedContentState("destination"),
                                        modifier = Modifier
                                            .align(
                                                when (destination) {
                                                    SampleDestination.Start -> Alignment.TopStart
                                                    SampleDestination.End -> Alignment.BottomEnd
                                                }
                                            )
                                            .background(Color.Yellow)
                                            .fillMaxSize(0.5f),
                                    ) {
                                        Box(
                                            Modifier
                                                .background(Color.Yellow)
                                                .fillParentAxisIfFixedOrWrap(),
                                        )
                                    }

                                }
                            }
                        }

                    },
                    paneDecorators = paneDecorators,
                    navEntryDecorators = navEntryDecorators,
                )
            }
            return displayState
        }
    }
}


sealed class SampleDestination(
    override val id: String
) : Node {
    data object Start : SampleDestination("start")
    data object End : SampleDestination("end")
}