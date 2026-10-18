package org.lyaaz.fucksensors

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.edit
import org.lyaaz.fucksensors.sensor.SensorEnvironment
import org.lyaaz.fucksensors.sensor.SensorLocation
import org.lyaaz.fucksensors.sensor.SensorMotion
import org.lyaaz.fucksensors.sensor.SensorType
import org.lyaaz.ui.SettingsScaffold
import org.lyaaz.ui.SettingsList
import org.lyaaz.ui.PreferenceGroup
import org.lyaaz.ui.PreferenceCategory
import org.lyaaz.ui.SwitchPreferenceItem
import org.lyaaz.ui.theme.AppTheme as Theme

class SettingsActivity : ComponentActivity() {

    private var currentUiMode: Int? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        currentUiMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        setContent {
            Theme(applyStatusBarColor = true) {
                SettingsScaffold(stringResource(R.string.app_name)) {
                    SettingsScreen()
                }
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val newUiMode = newConfig.uiMode and Configuration.UI_MODE_NIGHT_MASK
        if (newUiMode != currentUiMode) {
            recreate()
        }
    }
}

@Preview
@Composable
fun SettingsScreenPreview() {
    Theme(applyStatusBarColor = true) {
        SettingsScaffold(stringResource(R.string.app_name)) {
            SettingsScreen()
        }
    }
}

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val prefs = Utils.getPrefs(context)

    data class SensorData<T>(
        val type: Class<T>,
        val name: String,
        val stringType: String
    ) where T : Enum<T>, T : SensorType

    val cats = listOf(
        SensorData(SensorMotion::class.java, stringResource(R.string.title_motion_cate), Settings.PREF_MOTION),
        SensorData(SensorLocation::class.java, stringResource(R.string.title_location_cate), Settings.PREF_LOCATION),
        SensorData(
            SensorEnvironment::class.java,
            stringResource(R.string.title_environment_cate),
            Settings.PREF_ENVIRONMENT
        )
    )

    var ALL by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_ALL, true))
    }

    SettingsList {
        item {
            PreferenceGroup {
                SwitchPreferenceItem(
                    title = stringResource(id = R.string.title_all),
                    checked = ALL,
                    onCheckedChange = {
                        ALL = it
                        prefs.edit {
                            putBoolean(Settings.PREF_ALL, it)
                        }
                    },
                )
            }
        }
        items(cats) { (sensorType, title, key) ->
            var all by remember {
                mutableStateOf(prefs.getBoolean(key, true))
            }
            PreferenceCategory(title) {
                SwitchPreferenceItem(
                    title = stringResource(id = R.string.title_all),
                    enabled = ALL,
                    checked = all,
                    onCheckedChange = {
                        all = it
                        prefs.edit {
                            putBoolean(key, it)
                        }
                    }
                )
                sensorType.enumConstants!!.forEach { sensor ->
                    val key = sensor.type.toString()
                    var checked by remember {
                        mutableStateOf(prefs.getBoolean(key, true))
                    }
                    SwitchPreferenceItem(
                        title = sensor.name.removePrefix("TYPE_"),
                        enabled = ALL and all,
                        checked = checked,
                        onCheckedChange = {
                            checked = it
                            prefs.edit {
                                putBoolean(key, it)
                            }
                        }
                    )
                }
            }
        }
        item {
            PreferenceCategory(
                title = stringResource(R.string.title_others_cate)
            ) {
                var checked by remember {
                    mutableStateOf(prefs.getBoolean(Settings.PREF_OTHERS, true))
                }
                SwitchPreferenceItem(
                    title = stringResource(R.string.title_all),
                    checked = checked,
                    onCheckedChange = {
                        checked = it
                        prefs.edit {
                            putBoolean(Settings.PREF_OTHERS, it)
                        }
                    },
                )
            }
        }
    }
}
