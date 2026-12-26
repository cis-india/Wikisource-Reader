/**
 * Copyright (c) [2022 - Present] Stɑrry Shivɑm
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.cis_india.wsreader

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModelProvider
import org.cis_india.wsreader.helpers.NetworkObserver
import org.cis_india.wsreader.ui.screens.main.MainScreen
import org.cis_india.wsreader.ui.screens.settings.viewmodels.SettingsViewModel
import org.cis_india.wsreader.ui.screens.settings.viewmodels.ThemeMode
import org.cis_india.wsreader.ui.theme.AdjustEdgeToEdge
import org.cis_india.wsreader.ui.theme.WikisourceReaderTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.navigation.NavController

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var inAppUpdateManager: InAppUpdateManager
    private lateinit var networkObserver: NetworkObserver
    lateinit var settingsViewModel: SettingsViewModel
    private lateinit var mainViewModel: MainViewModel
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        networkObserver = NetworkObserver(applicationContext)
        settingsViewModel = ViewModelProvider(this)[SettingsViewModel::class.java]
        mainViewModel = ViewModelProvider(this)[MainViewModel::class.java]

        // Install splash screen before setting content.
        splashScreen.setKeepOnScreenCondition {
            mainViewModel.isLoading.value
        }

        WindowCompat.enableEdgeToEdge(window)

        inAppUpdateManager = InAppUpdateManager(this)
        inAppUpdateManager.start()

        setContent {
            WikisourceReaderTheme(settingsViewModel = settingsViewModel) {
                AdjustEdgeToEdge(
                    activity = this,
                    themeState = settingsViewModel.theme.observeAsState(ThemeMode.Auto).value
                )

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val startDestination by mainViewModel.startDestination
                    val status by networkObserver.observe().collectAsState(
                        initial = NetworkObserver.Status.Unavailable
                    )

                    MainScreen(
                        intent = intent,
                        startDestination = startDestination,
                        networkStatus = status
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        inAppUpdateManager.onResume()
    }

    override fun onDestroy() {
        super.onDestroy()
        inAppUpdateManager.onDestroy()
    }

    override fun onPause() {
        super.onPause()
    }
}
