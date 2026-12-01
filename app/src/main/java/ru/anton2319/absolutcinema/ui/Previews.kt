package ru.anton2319.absolutcinema.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import ru.anton2319.absolutcinema.model.InterruptBanner
import ru.anton2319.absolutcinema.model.SampleData
import ru.anton2319.absolutcinema.ui.calibrate.CalibrateScreen
import ru.anton2319.absolutcinema.ui.devices.DeviceListScreen
import ru.anton2319.absolutcinema.ui.devices.DeviceReadingsScreen
import ru.anton2319.absolutcinema.ui.home.HomeScreen
import ru.anton2319.absolutcinema.ui.interrupt.EventLogScreen
import ru.anton2319.absolutcinema.ui.interrupt.InterruptBannerCard
import ru.anton2319.absolutcinema.ui.interrupt.ImportantNumbersScreen
import ru.anton2319.absolutcinema.ui.interrupt.InterruptModeScreen
import ru.anton2319.absolutcinema.ui.profile.ProfileScreen
import ru.anton2319.absolutcinema.ui.volume.MaximumVolumeScreen
import ru.anton2319.absolutcinema.model.LightsSettings
import ru.anton2319.absolutcinema.model.RoomControls
import ru.anton2319.absolutcinema.ui.lights.LightsScreen
import ru.anton2319.absolutcinema.model.VolumeSettings
import ru.anton2319.absolutcinema.ui.room.RoomControlsScreen
import ru.anton2319.absolutcinema.ui.theme.AbsolutCinemaTheme

private const val PHONE = "spec:width=392dp,height=852dp,dpi=420"

@Preview(device = PHONE, showSystemUi = true)
@Composable
private fun HomePreview() = AbsolutCinemaTheme {
    HomeScreen(SampleData.home, onProfileClick = {}, onCalibrateClick = {}, onSeeAllDevicesClick = {})
}

@Preview(device = PHONE, showSystemUi = true)
@Composable
private fun CalibratePreview() = AbsolutCinemaTheme {
    CalibrateScreen(SampleData.calibration, onCancel = {})
}

@Preview(device = PHONE, showSystemUi = true)
@Composable
private fun ProfilePreview() = AbsolutCinemaTheme {
    ProfileScreen(onBack = {}, onAccountClick = {}, onInterruptModeClick = {}, onEventLogClick = {}, onLogOut = {})
}

@Preview(device = PHONE, showSystemUi = true)
@Composable
private fun DeviceListPreview() = AbsolutCinemaTheme {
    DeviceListScreen(SampleData.deviceList, onBack = {}, onDeviceClick = {}, onAddDevice = {}, onCreateGroup = {})
}

@Preview(device = PHONE, showSystemUi = true)
@Composable
private fun DeviceReadingsPreview() = AbsolutCinemaTheme {
    DeviceReadingsScreen(SampleData.deviceDetail("light-spot-1"), onBack = {})
}

@Preview(device = PHONE, showSystemUi = true)
@Composable
private fun InterruptModePreview() = AbsolutCinemaTheme {
    InterruptModeScreen(
        rules = SampleData.interruptSettings.rules,
        onBack = {},
        importantNumberCount = SampleData.interruptSettings.importantNumbers.size,
    )
}

@Preview(device = PHONE, showSystemUi = true)
@Composable
private fun InterruptBannerPreview() = AbsolutCinemaTheme {
    InterruptBannerCard(
        InterruptBanner(
            reasons = listOf("Call from Mom (5195550123)", "Left speaker disconnected, Right speaker lost power"),
            detail = "Playback paused, lights raised to 60%",
        ),
    )
}

@Preview(device = PHONE, showSystemUi = true)
@Composable
private fun ImportantNumbersPreview() = AbsolutCinemaTheme {
    ImportantNumbersScreen(
        numbers = SampleData.interruptSettings.importantNumbers,
        onBack = {},
        onAdd = { _, _ -> null },
        onRemove = {},
    )
}

@Preview(device = PHONE, showSystemUi = true)
@Composable
private fun EventLogPreview() = AbsolutCinemaTheme {
    EventLogScreen(SampleData.eventLog, onBack = {})
}

@Preview(device = PHONE, showSystemUi = true)
@Composable
private fun MaximumVolumePreview() = AbsolutCinemaTheme {
    MaximumVolumeScreen(
        settings = VolumeSettings(maxVolume = 60, volume = 60),
        onBack = {},
        onMaxVolumeChange = {},
        onVolumeStep = {},
    )
}

@Preview(device = PHONE, showSystemUi = true)
@Composable
private fun RoomControlsPreview() = AbsolutCinemaTheme {
    RoomControlsScreen(
        controls = RoomControls(projectorOn = true, brightness = 70, targetTemperature = 22),
        onBack = {},
        onProjectorToggle = {},
        onBrightnessChange = {},
        onTemperatureStep = {},
    )
}

@Preview(device = PHONE, showSystemUi = true)
@Composable
private fun LightsPreview() = AbsolutCinemaTheme {
    LightsScreen(
        settings = LightsSettings(level = 15, showPlaying = true),
        onBack = {},
        onLevelChange = {},
        onShowToggle = {},
        onMovement = {},
    )
}
