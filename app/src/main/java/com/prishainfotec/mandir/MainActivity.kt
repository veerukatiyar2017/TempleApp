package com.prishainfotec.mandir

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.layout.ContentScale
import com.prishainfotec.mandir.data.model.GodItem
import androidx.compose.runtime.setValue
import ui.screens.TempleScreen
import java.util.Calendar
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import com.google.android.gms.ads.MobileAds
import ui.screens.BannerAd
import ui.screens.InterstitialAdManage
import androidx.compose.material3.CircularProgressIndicator
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        MobileAds.initialize(this) {}
        setContent {
           //
            var showTemple by remember {
                mutableStateOf(false)
            }
            val adManager = remember {
                InterstitialAdManage(this@MainActivity)
            }

            LaunchedEffect(Unit) {
                adManager.loadAd {
                    adManager.showAd {
                        showTemple = true
                    }
                }
            }
            if (showTemple) {
                TempleHomeScreen()
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@Composable
fun TempleHomeScreen() {

    val gods = remember {
        listOf(
            GodItem(
                name = "Surya dev",
                image = R.drawable.sunday_god_icon,
                banner = R.drawable.sunday_god
            ),
            GodItem(
                name = "Shiv",
                image = R.drawable.shiv,
                banner = R.drawable.lordshiv_banner
            ),
            GodItem(
                name = "Hanuman",
                image = R.drawable.hanuman,
                banner = R.drawable.hanuman_banner
            ),
            GodItem(
                name = "Ganesh",
                image = R.drawable.ganesha_icon,
                banner = R.drawable.lord_ganesha
            ),
            GodItem(
                name = "Vishnu",
                image = R.drawable.lord_vishnu_icon,
                banner = R.drawable.lord_vishnu
            ),
            GodItem(
                name = "Laxmi",
                image = R.drawable.lakshmi_icon,
                banner = R.drawable.laxmiji
            ),
            GodItem(
                name = "Shani Dev",
                image = R.drawable.lord_sani_icon,
                banner = R.drawable.shanidev
            )
        )
    }

    // Get today's weekday.
    // Calendar.SUNDAY = 1, MONDAY = 2 ... SATURDAY = 7
    val today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)

    var selectedBanner by remember {
        mutableStateOf(gods[today - Calendar.SUNDAY].banner)
    }

    // Track the last detected weekday.
    var lastKnownDay by remember {
        mutableStateOf(today)
    }

    // Automatically update the banner when the day changes.
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            val currentDay = Calendar.getInstance()
                .get(Calendar.DAY_OF_WEEK)

            // Change banner only when the weekday changes.
            if (currentDay != lastKnownDay) {
                selectedBanner =
                    gods[currentDay - Calendar.SUNDAY].banner
                lastKnownDay = currentDay
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF2C0B00), Color(0xFF5E2A00))
                    )
                )
        )
        {
            // Header
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .weight(0.08f),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//            }

            // Deity Horizontal List
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.16f),
                contentPadding = PaddingValues(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(gods) { item ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .padding(6.dp)
                            .clickable {
                                selectedBanner = item.banner
                            }
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFFFC107),
                            modifier = Modifier.size(55.dp)
                        ) {
                            Image(
                                painter = painterResource(id = item.image),
                                contentDescription = item.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(item.name, color = Color.White, fontSize = 11.sp)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.76f)
            ) {
                TempleScreen(
                    image = selectedBanner
                )
               // Spacer(modifier = Modifier.weight(0.76f))

                // Banner advertisement
                BannerAd()
            }
        }
    }
}
