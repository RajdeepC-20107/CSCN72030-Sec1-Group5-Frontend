package ru.anton2319.absolutcinema.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import com.scadahmi.client.api.endpoint.commands.SetAirConditionerTarget
import com.scadahmi.client.api.endpoint.commands.SetLightsBrightness
import com.scadahmi.client.api.endpoint.commands.SetProjectorBrightness
import com.scadahmi.client.api.endpoint.commands.SetProjectorPower
import com.scadahmi.client.api.endpoint.commands.SetSpeakerVolume
import com.scadahmi.client.api.endpoint.commands.SetSpeakerMaxVolume
import com.scadahmi.client.api.endpoint.commands.RenameDevice
import com.scadahmi.client.api.endpoint.devices.RemoveDevice
import com.scadahmi.client.api.endpoint.devices.GetDevices
import com.scadahmi.client.api.endpoint.show.EndShow
import com.scadahmi.client.api.endpoint.show.GetShowState
import com.scadahmi.client.api.endpoint.show.StartShow
import kotlinx.coroutines.launch
import ru.anton2319.absolutcinema.BuildConfig
import ru.anton2319.absolutcinema.api.ApiResult
import ru.anton2319.absolutcinema.api.CommandResult
import ru.anton2319.absolutcinema.api.createApiClient
import ru.anton2319.absolutcinema.api.getUiState
import ru.anton2319.absolutcinema.api.mapDeviceList
import ru.anton2319.absolutcinema.api.model.dto.*
import ru.anton2319.absolutcinema.api.model.toRemovePayload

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
import com.scadahmi.client.api.endpoint.show.NextTrackShow
import com.scadahmi.client.api.endpoint.show.PrevTrackShow
import ru.anton2319.absolutcinema.model.DeviceListUiState
import ru.anton2319.absolutcinema.model.HomeUiState
import ru.anton2319.absolutcinema.model.InterruptSession
import ru.anton2319.absolutcinema.model.LightsSettings
import ru.anton2319.absolutcinema.model.NowPlaying
import ru.anton2319.absolutcinema.model.RoomControls
import ru.anton2319.absolutcinema.model.RoomLayout
import ru.anton2319.absolutcinema.model.SampleData
import ru.anton2319.absolutcinema.model.SpeakerPlacement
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
    val client = remember { createApiClient(BuildConfig.API_BASE_URL) }
    val getDevices = remember(client) { GetDevices(client) }
    val getShowState = remember(client) { GetShowState(client) }
    val startShow = remember(client) { StartShow(client) }
    val endShow = remember(client) { EndShow(client) }
    val prevTrack = remember(client) { PrevTrackShow(client) }
    val nextTrack = remember(client) { NextTrackShow(client) }
    val setLightsBrightness = remember(client) { SetLightsBrightness(client) }
    val setProjectorBrightness = remember(client) { SetProjectorBrightness(client) }
    val setProjectorPower = remember(client) { SetProjectorPower(client) }
    val setSpeakerVolume = remember(client) { SetSpeakerVolume(client) }
    val setSpeakerMaxVolume = remember(client) { SetSpeakerMaxVolume(client) }
    val setAcTarget = remember(client) { SetAirConditionerTarget(client) }
    val renameDevice = remember(client) { RenameDevice(client) }
    val removeDevice = remember(client) { RemoveDevice(client) }
    val scope = rememberCoroutineScope()
    var liveDevices by remember { mutableStateOf<List<DeviceStateDto>>(emptyList()) }
    var snapshotVersion by remember { mutableStateOf(0) }
    var showPlaying by remember { mutableStateOf(false) }
    var apiLoading by remember { mutableStateOf(true) }
    var apiMessage by remember { mutableStateOf<String?>(null) }

    suspend fun refreshFromHub() {
        apiLoading = true
        apiMessage = null
        when (val result = getDevices(snapshotVersion)) {
            is ApiResult.Ok -> result.value?.let { snapshot ->
                liveDevices = snapshot.devices
                snapshotVersion = snapshot.version
            }
            is ApiResult.Rejected -> apiMessage = "Devices: HTTP ${result.status} — ${result.error}"
            is ApiResult.Failed -> apiMessage = "Devices: ${result.cause.message ?: "Request failed"}"
        }
        when (val result = getShowState()) {
            is ApiResult.Ok -> showPlaying = result.value.playing
            is ApiResult.Rejected -> apiMessage = "Show state: HTTP ${result.status} — ${result.error}"
            is ApiResult.Failed -> apiMessage = "Show state: ${result.cause.message ?: "Request failed"}"
        }
        apiLoading = false
    }

    suspend fun reportHubCommand(result: CommandResult): Boolean {
        return when (result) {
            is ApiResult.Ok -> {
                if (!result.value.success) {
                    apiMessage = result.value.error ?: "Command rejected"
                    false
                } else {
                    apiMessage = null
                    refreshFromHub()
                    true
                }
            }
            is ApiResult.Rejected -> {
                apiMessage = "HTTP ${result.status}: ${result.error}"
                false
            }
            is ApiResult.Failed -> {
                apiMessage = result.cause.message ?: "Command failed"
                false
            }
        }
    }

    suspend fun adjustDevice(id: String, delta: Int) {
        val device = liveDevices.firstOrNull { it.guid == id } ?: return
        val result = when (device) {
            is LightsStateDto -> setLightsBrightness(listOf(id), (device.brightness.toInt() + delta).coerceIn(0, 100))
            is ProjectorStateDto -> setProjectorBrightness(listOf(id), (device.brightness.toInt() + delta).coerceIn(0, 100))
            is StereoSpeakerStateDto -> setSpeakerVolume(listOf(id), (device.volume.toInt() + delta).coerceIn(0, 100))
            is AirConditionerStateDto -> setAcTarget(listOf(id), (device.targetTemperature.toInt() + delta).coerceIn(16, 30))
            else -> null
        }
        if (result != null) reportHubCommand(result)
    }

    LaunchedEffect(Unit) { refreshFromHub() }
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
    val interrupted = session.isInterrupted(settings)

    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                state = HomeUiState(
                    nowPlaying = NowPlaying(
                        title = "Cinema show",
                        artist = "AbsolutCinema Hub",
                        isPlaying = showPlaying && !interrupted,
                    ),
                    room = RoomLayout(
                        speakers = listOf(
                            SpeakerPlacement(x = 0.15f, y = 0.2f, rotationDegrees = -35f),
                            SpeakerPlacement(x = 0.85f, y = 0.2f, rotationDegrees = 35f),
                        ),
                        seatX = 0.5f,
                        seatY = 0.5f,
                    ),
                    pinned = liveDevices.take(2).map { dto ->
                        when (dto) {
                            is LightsStateDto -> ru.anton2319.absolutcinema.model.DeviceControl.Stepper(dto.name, "${dto.brightness.toInt()}%")
                            is StereoSpeakerStateDto -> ru.anton2319.absolutcinema.model.DeviceControl.Stepper(dto.name, "${dto.volume.toInt()}%")
                            is AirConditionerStateDto -> ru.anton2319.absolutcinema.model.DeviceControl.Stepper(dto.name, "${dto.targetTemperature.toInt()}°C")
                            is ProjectorStateDto -> ru.anton2319.absolutcinema.model.DeviceControl.Toggle(dto.name, dto.powerOn)
                            else -> ru.anton2319.absolutcinema.model.DeviceControl.Readout(dto.name, "Connected")
                        }
                    },
                ),
                onProfileClick = { navController.navigate(Routes.PROFILE) { launchSingleTop = true } },
                onCalibrateClick = { navController.navigate(Routes.CALIBRATE) { launchSingleTop = true } },
                onSeeAllDevicesClick = { navController.navigate(Routes.DEVICES) { launchSingleTop = true } },
                onPreviousTrack = {
                    if (!interrupted && !apiLoading) scope.launch {
                        apiLoading = true
                        val result = prevTrack()
                        when (result) {
                            is ApiResult.Ok -> {
                                apiMessage = if (result.value.success) null else result.value.error
                                showPlaying = result.value.data?.playing ?: !showPlaying
                            }
                            is ApiResult.Rejected -> apiMessage = "HTTP ${result.status}: ${result.error}"
                            is ApiResult.Failed -> apiMessage = result.cause.message ?: "Show command failed"
                        }
                        refreshFromHub()
                    }
                },
                onPlayPause = {
                    if (!interrupted && !apiLoading) scope.launch {
                        apiLoading = true
                        val result = if (showPlaying) endShow() else startShow()
                        when (result) {
                            is ApiResult.Ok -> {
                                apiMessage = if (result.value.success) null else result.value.error
                                showPlaying = result.value.data?.playing ?: !showPlaying
                            }
                            is ApiResult.Rejected -> apiMessage = "HTTP ${result.status}: ${result.error}"
                            is ApiResult.Failed -> apiMessage = result.cause.message ?: "Show command failed"
                        }
                        refreshFromHub()
                    }
                },
                onNextTrack = {
                    if (!interrupted && !apiLoading) scope.launch {
                        apiLoading = true
                        val result = nextTrack()
                        when (result) {
                            is ApiResult.Ok -> {
                                apiMessage = if (result.value.success) null else result.value.error
                                showPlaying = result.value.data?.playing ?: !showPlaying
                            }
                            is ApiResult.Rejected -> apiMessage = "HTTP ${result.status}: ${result.error}"
                            is ApiResult.Failed -> apiMessage = result.cause.message ?: "Show command failed"
                        }
                        refreshFromHub()
                    }
                },
                noInterrupt = settings.noInterrupt,
                interruptBanner = session.banner(settings),
                hubLoading = apiLoading,
                hubMessage = apiMessage,
                onHubRefresh = { scope.launch { refreshFromHub() } },
                onPinnedStep = { index, delta ->
                    liveDevices.getOrNull(index)?.let { dto -> scope.launch { adjustDevice(dto.guid, delta) } }
                },
                onPinnedToggle = { index, on ->
                    val dto = liveDevices.getOrNull(index)
                    if (dto is ProjectorStateDto) scope.launch { reportHubCommand(setProjectorPower(listOf(dto.guid), on)) }
                },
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
                onMaxVolumeChange = { value ->
                    volume = volume.withMaxVolume(value)
                    val speakers = liveDevices.filterIsInstance<StereoSpeakerStateDto>().map { it.guid }
                    if (speakers.isNotEmpty()) scope.launch { reportHubCommand(setSpeakerMaxVolume(speakers, value)) }
                },
                onVolumeStep = { delta ->
                    volume = volume.stepVolume(delta)
                    val speakers = liveDevices.filterIsInstance<StereoSpeakerStateDto>()
                    if (speakers.isNotEmpty()) scope.launch {
                        speakers.forEach { reportHubCommand(setSpeakerVolume(listOf(it.guid), (it.volume.toInt() + delta * VolumeSettings.STEP).coerceIn(0, volume.maxVolume))) }
                    }
                },
            )
        }
        composable(Routes.ROOM_CONTROLS) {
            RoomControlsScreen(
                controls = room,
                onBack = { navController.popBackStack() },
                onProjectorToggle = { on ->
                    room = room.withProjectorOn(on)
                    val projectors = liveDevices.filterIsInstance<ProjectorStateDto>().map { it.guid }
                    if (projectors.isNotEmpty()) scope.launch { reportHubCommand(setProjectorPower(projectors, on)) }
                },
                onBrightnessChange = { value ->
                    room = room.withBrightness(value)
                    val projectors = liveDevices.filterIsInstance<ProjectorStateDto>().map { it.guid }
                    if (projectors.isNotEmpty()) scope.launch { projectors.forEach { reportHubCommand(setProjectorBrightness(listOf(it), value)) } }
                },
                onTemperatureStep = { delta ->
                    room = room.stepTargetTemperature(delta)
                    val air = liveDevices.filterIsInstance<AirConditionerStateDto>()
                    if (air.isNotEmpty()) scope.launch { air.forEach { reportHubCommand(setAcTarget(listOf(it.guid), room.targetTemperature)) } }
                },
            )
        }
        composable(Routes.LIGHTS) {
            LightsScreen(
                settings = lights,
                onBack = { navController.popBackStack() },
                onLevelChange = { value ->
                    lights = lights.withLevel(value)
                    val ids = liveDevices.filterIsInstance<LightsStateDto>().map { it.guid }
                    if (ids.isNotEmpty()) scope.launch { reportHubCommand(setLightsBrightness(ids, value)) }
                },
                onShowToggle = { playing ->
                    lights = lights.withShowPlaying(playing)
                    if (!apiLoading) scope.launch {
                        apiLoading = true
                        val result = if (playing) startShow() else endShow()
                        when (result) {
                            is ApiResult.Ok -> { apiMessage = result.value.error; showPlaying = result.value.data?.playing ?: playing }
                            is ApiResult.Rejected -> apiMessage = "HTTP ${result.status}: ${result.error}"
                            is ApiResult.Failed -> apiMessage = result.cause.message ?: "Show command failed"
                        }
                        refreshFromHub()
                    }
                },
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
                state = if (liveDevices.isNotEmpty()) liveDevices.mapDeviceList() else DeviceListUiState(sections = listOf()),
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
                state = liveDevices.firstOrNull { it.guid == id }?.getUiState() ?: SampleData.deviceDetail(id),
                onBack = { navController.popBackStack() },
                onPowerChange = { on ->
                    val dto = liveDevices.firstOrNull { it.guid == id }
                    if (dto is ProjectorStateDto) scope.launch { reportHubCommand(setProjectorPower(listOf(id), on)) }
                },
                onStep = { _, delta -> scope.launch { adjustDevice(id, delta) } },
                onRename = { newName ->
                    scope.launch { reportHubCommand(renameDevice(id, newName)) }
                },
                onRemove = {
                    val payload = liveDevices.firstOrNull { it.guid == id }?.toRemovePayload()
                    if (payload != null) scope.launch {
                        if (reportHubCommand(removeDevice(payload))) navController.popBackStack()
                    } else {
                        apiMessage = "This device type cannot be removed through the Hub API."
                    }
                },
            )
        }
    }
}

private fun nowTime(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
