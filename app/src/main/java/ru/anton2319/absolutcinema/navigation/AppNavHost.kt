package ru.anton2319.absolutcinema.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.anton2319.absolutcinema.model.InterruptSession
import ru.anton2319.absolutcinema.model.LightsSettings
import ru.anton2319.absolutcinema.model.RoomControls
import ru.anton2319.absolutcinema.model.SampleData
import ru.anton2319.absolutcinema.model.VolumeSettings
import ru.anton2319.absolutcinema.model.addNumber
import ru.anton2319.absolutcinema.model.banner
import ru.anton2319.absolutcinema.model.endCall
import ru.anton2319.absolutcinema.model.incomingCall
import ru.anton2319.absolutcinema.model.isInterrupted
import ru.anton2319.absolutcinema.model.removeNumber
import ru.anton2319.absolutcinema.model.setFault
import ru.anton2319.absolutcinema.model.stepTargetTemperature
import ru.anton2319.absolutcinema.model.stepVolume
import ru.anton2319.absolutcinema.model.withBrightness
import ru.anton2319.absolutcinema.model.withFaultThreshold
import ru.anton2319.absolutcinema.model.withLevel
import ru.anton2319.absolutcinema.model.withMovement
import ru.anton2319.absolutcinema.model.withShowPlaying
import ru.anton2319.absolutcinema.model.withMaxVolume
import ru.anton2319.absolutcinema.model.withNoInterrupt
import ru.anton2319.absolutcinema.model.withProjectorOn
import ru.anton2319.absolutcinema.model.withRule
import ru.anton2319.absolutcinema.ui.calibrate.CalibrateScreen
import ru.anton2319.absolutcinema.ui.components.PlaceholderScreen
import ru.anton2319.absolutcinema.ui.devices.DeviceListScreen
import ru.anton2319.absolutcinema.ui.devices.DeviceReadingsScreen
import ru.anton2319.absolutcinema.ui.home.HomeScreen
import ru.anton2319.absolutcinema.ui.interrupt.EventLogScreen
import ru.anton2319.absolutcinema.ui.interrupt.ImportantNumbersScreen
import ru.anton2319.absolutcinema.ui.interrupt.InterruptModeScreen
import ru.anton2319.absolutcinema.ui.interrupt.InterruptSimulation
import ru.anton2319.absolutcinema.ui.lights.LightsScreen
import ru.anton2319.absolutcinema.ui.profile.ProfileScreen
import ru.anton2319.absolutcinema.ui.room.RoomControlsScreen
import ru.anton2319.absolutcinema.ui.volume.MaximumVolumeScreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Routes {
    const val HOME = "home"
    const val CALIBRATE = "calibrate"
    const val PROFILE = "profile"
    const val ACCOUNT = "profile/account"
    const val INTERRUPT_MODE = "interrupt-mode"
    const val IMPORTANT_NUMBERS = "interrupt-mode/numbers"
    const val EVENT_LOG = "event-log"
    const val MAX_VOLUME = "max-volume"
    const val ROOM_CONTROLS = "room-controls"
    const val LIGHTS = "lights"
    const val DEVICES = "devices"
    const val ADD_DEVICE = "devices/add"
    const val CREATE_GROUP = "devices/group"

    const val DEVICE_ID = "deviceId"
    const val DEVICE = "device/{$DEVICE_ID}"
    fun device(id: String) = "device/$id"
}

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    // Interrupt settings live here so every screen sees the same values.
    // TODO: load and save them through the Hub (SCRUM-18).
    var settings by remember { mutableStateOf(SampleData.interruptSettings) }
    // What is happening now: the call in progress, failed devices and the log of what the app did.
    // The Hub will report these once it is connected (SCRUM-18); for now they are simulated.
    var session by remember { mutableStateOf(InterruptSession()) }
    // The speaker volume and its maximum. TODO: load and save them through the Hub (SCRUM-18).
    var volume by remember { mutableStateOf(VolumeSettings()) }
    // The projector and the target temperature. TODO: load and save them through the Hub (SCRUM-18).
    var room by remember { mutableStateOf(RoomControls()) }
    // The light level and the show. TODO: load and save them through the Hub (SCRUM-18).
    var lights by remember { mutableStateOf(LightsSettings()) }
    var userPlaying by remember { mutableStateOf(SampleData.home.nowPlaying.isPlaying) }
    val interrupted = session.isInterrupted(settings)

    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                state = SampleData.home.copy(
                    nowPlaying = SampleData.home.nowPlaying.copy(isPlaying = userPlaying && !interrupted),
                ),
                onProfileClick = { navController.navigate(Routes.PROFILE) { launchSingleTop = true } },
                onCalibrateClick = { navController.navigate(Routes.CALIBRATE) { launchSingleTop = true } },
                onSeeAllDevicesClick = { navController.navigate(Routes.DEVICES) { launchSingleTop = true } },
                onPlayPause = { if (!interrupted) userPlaying = !userPlaying },
                noInterrupt = settings.noInterrupt,
                interruptBanner = session.banner(settings),
            )
        }

        composable(Routes.CALIBRATE) {
            CalibrateScreen(
                state = SampleData.calibration,
                onCancel = { navController.popBackStack() },
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onAccountClick = { navController.navigate(Routes.ACCOUNT) },
                onInterruptModeClick = { navController.navigate(Routes.INTERRUPT_MODE) },
                onEventLogClick = { navController.navigate(Routes.EVENT_LOG) },
                onLogOut = { /* TODO: sign out, then navigate to a login screen */ },
                onMaxVolumeClick = { navController.navigate(Routes.MAX_VOLUME) },
                onRoomControlsClick = { navController.navigate(Routes.ROOM_CONTROLS) },
                onLightsClick = { navController.navigate(Routes.LIGHTS) },
            )
        }
        composable(Routes.MAX_VOLUME) {
            MaximumVolumeScreen(
                settings = volume,
                onBack = { navController.popBackStack() },
                onMaxVolumeChange = { volume = volume.withMaxVolume(it) },
                onVolumeStep = { delta -> volume = volume.stepVolume(delta) },
            )
        }
        composable(Routes.ROOM_CONTROLS) {
            RoomControlsScreen(
                controls = room,
                onBack = { navController.popBackStack() },
                onProjectorToggle = { room = room.withProjectorOn(it) },
                onBrightnessChange = { room = room.withBrightness(it) },
                onTemperatureStep = { delta -> room = room.stepTargetTemperature(delta) },
            )
        }
        composable(Routes.LIGHTS) {
            LightsScreen(
                settings = lights,
                onBack = { navController.popBackStack() },
                onLevelChange = { lights = lights.withLevel(it) },
                onShowToggle = { lights = lights.withShowPlaying(it) },
                onMovement = { lights = lights.withMovement() },
            )
        }
        composable(Routes.ACCOUNT) {
            PlaceholderScreen("Profile", "Account details will go here.", onBack = { navController.popBackStack() })
        }
        composable(Routes.INTERRUPT_MODE) {
            InterruptModeScreen(
                rules = settings.rules,
                onBack = { navController.popBackStack() },
                onRuleToggle = { id, enabled -> settings = settings.withRule(id, enabled) },
                noInterrupt = settings.noInterrupt,
                onNoInterruptChange = { settings = settings.withNoInterrupt(it) },
                importantNumberCount = settings.importantNumbers.size,
                onImportantNumbersClick = { navController.navigate(Routes.IMPORTANT_NUMBERS) },
                faultThreshold = settings.faultThreshold,
                onFaultThresholdStep = { delta ->
                    settings = settings.withFaultThreshold(settings.faultThreshold + delta)
                },
                simulation = InterruptSimulation(
                    callActive = session.activeCall != null,
                    importantCaller = settings.importantNumbers.firstOrNull(),
                    unknownCaller = SampleData.UNKNOWN_CALLER,
                    faultTargets = SampleData.simulatedFaults,
                    failedIds = session.faults.map { it.deviceId }.toSet(),
                ),
                onSimulateCall = { number -> session = session.incomingCall(settings, number, nowTime()) },
                onEndCall = { session = session.endCall(settings, nowTime()) },
                onFaultToggle = { fault, failed -> session = session.setFault(settings, fault, failed, nowTime()) },
            )
        }
        composable(Routes.IMPORTANT_NUMBERS) {
            ImportantNumbersScreen(
                numbers = settings.importantNumbers,
                onBack = { navController.popBackStack() },
                onAdd = { number, label ->
                    val result = settings.addNumber(number, label)
                    settings = result.settings
                    result.error
                },
                onRemove = { number -> settings = settings.removeNumber(number) },
            )
        }
        composable(Routes.EVENT_LOG) {
            EventLogScreen(entries = session.log + SampleData.eventLog, onBack = { navController.popBackStack() })
        }

        composable(Routes.DEVICES) {
            DeviceListScreen(
                state = SampleData.deviceList,
                onBack = { navController.popBackStack() },
                onDeviceClick = { id -> navController.navigate(Routes.device(id)) },
                onAddDevice = { navController.navigate(Routes.ADD_DEVICE) },
                onCreateGroup = { navController.navigate(Routes.CREATE_GROUP) },
            )
        }
        composable(Routes.ADD_DEVICE) {
            PlaceholderScreen("Add device", "Pairing and discovery will go here.", onBack = { navController.popBackStack() })
        }
        composable(Routes.CREATE_GROUP) {
            PlaceholderScreen("Create group", "Pick devices to control together.", onBack = { navController.popBackStack() })
        }

        composable(
            route = Routes.DEVICE,
            arguments = listOf(navArgument(Routes.DEVICE_ID) { type = NavType.StringType }),
        ) { entry ->
            val id = entry.arguments?.getString(Routes.DEVICE_ID).orEmpty()
            DeviceReadingsScreen(
                state = SampleData.deviceDetail(id),
                onBack = { navController.popBackStack() },
                onRemove = { /* TODO: remove device, then */ navController.popBackStack() },
            )
        }
    }
}

private fun nowTime(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
