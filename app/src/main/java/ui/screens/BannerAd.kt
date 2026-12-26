package ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.*

@Composable
fun BannerAd(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val adView = remember {
        AdView(context).apply {
            // Google official test banner ID
            adUnitId = "ca-app-pub-3940256099942544/9214589741"

            setAdSize(
                AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                    context,
                    context.resources.displayMetrics.widthPixels /
                            context.resources.displayMetrics.density.toInt()
                )
            )

            loadAd(AdRequest.Builder().build())
        }
    }

    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { adView }
    )

    DisposableEffect(adView) {
        onDispose {
            adView.destroy()
        }
    }
}
