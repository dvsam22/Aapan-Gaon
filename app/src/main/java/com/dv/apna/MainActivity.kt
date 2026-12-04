package com.dv.apna

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.dv.apna.core.datastore.PreferenceManager
import com.dv.apna.core.theme.AapanGavTheme
import com.dv.apna.core.navigation.RootNavGraph
import com.dv.apna.core.navigation.Route
import androidx.navigation.compose.rememberNavController
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.content.Intent
import androidx.navigation.NavHostController
import com.dv.apna.core.config.RemoteConfigManager
import com.dv.apna.core.utils.InAppUpdateManager

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var preferenceManager: PreferenceManager

    @Inject
    lateinit var remoteConfigManager: RemoteConfigManager

    private lateinit var inAppUpdateManager: InAppUpdateManager

    private var navController: NavHostController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge()
        subscribeToSavedVillageTopic()

        // Check Google Play Store for App Updates & launch native bottom sheet
        inAppUpdateManager = InAppUpdateManager(this)
        inAppUpdateManager.checkForUpdate()

        // Extract notification data from Intent Bundle
        val id = intent?.getStringExtra("id") ?: intent?.getStringExtra("notification_id")
        val type = intent?.getStringExtra("type") ?: intent?.getStringExtra("notification_type")

        setContent {
            AapanGavTheme {
                val controller = rememberNavController()
                navController = controller
                RootNavGraph(
                    navController = controller,
                    startDestination = Route.Splash(notificationId = id, notificationType = type)
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val id = intent.getStringExtra("id") ?: intent.getStringExtra("notification_id")
        val type = intent.getStringExtra("type") ?: intent.getStringExtra("notification_type")
        if (!type.isNullOrBlank() || !id.isNullOrBlank()) {
            navController?.let { nav ->
                when (type?.lowercase()) {
                    "news" -> if (!id.isNullOrBlank()) nav.navigate(Route.NewsDetails(id)) else nav.navigate(Route.News)
                    "notice" -> if (!id.isNullOrBlank()) nav.navigate(Route.NoticeDetails(id)) else nav.navigate(Route.News)
                    "mandi", "mandi_buyers" -> nav.navigate(Route.TodayMarket)
                    "family", "family_tent", "family_catering", "family_dj", "family_halls" -> nav.navigate(Route.FamilyFunction)
                    "labour", "construction" -> nav.navigate(Route.Construction)
                    "transport" -> nav.navigate(Route.Transport)
                    "health" -> nav.navigate(Route.Health)
                    "add_business" -> nav.navigate(Route.AddBusiness)
                    "home", "bounce" -> nav.navigate(Route.Home)
                    else -> if (!id.isNullOrBlank()) nav.navigate(Route.NotificationDetails(id)) else nav.navigate(Route.Home)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::inAppUpdateManager.isInitialized) {
            inAppUpdateManager.resumeUpdateIfInProgress()
        }
    }

    private fun subscribeToSavedVillageTopic() {
        FirebaseMessaging.getInstance().subscribeToTopic("news")
        FirebaseMessaging.getInstance().subscribeToTopic("mandi")
        lifecycleScope.launch {
            val savedId = preferenceManager.villageId.firstOrNull()
            val blockTopic = com.dv.apna.core.datastore.PreferenceManager.resolveBlockId(savedId)
            FirebaseMessaging.getInstance().subscribeToTopic(blockTopic)
        }
    }
}
