package ui.screens
import android.annotation.SuppressLint
import android.media.MediaPlayer
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.prishainfotec.mandir.R
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import com.prishainfotec.mandir.data.model.FlowerParticle
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.key
import kotlin.random.Random
import kotlinx.coroutines.delay
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import android.app.Activity
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.saveable.rememberSaveable

@SuppressLint("UnusedBoxWithConstraintsScope")

enum class TempleMode {
    NONE,
    AARTI,
    FLOWERS,
    MUSIC,
    SHANKH
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun TempleScreen(image: Int) {

    val context = LocalContext.current
    val activity = context as Activity

    val interstitialAdManage = remember(activity) {
        InterstitialAdManage(activity)
    }

    LaunchedEffect(interstitialAdManage) {
        interstitialAdManage.loadAd()
    }

    val scope = rememberCoroutineScope()
    val interactionSource = remember { MutableInteractionSource() }
    // ------------------------------------------------
    // MEDIA PLAYERS
    // ------------------------------------------------
    val bellPlayer = remember {
        MediaPlayer.create(context, R.raw.bell_sound)
    }
    val shankhPlayer = remember {
        MediaPlayer.create(context, R.raw.shankh_sound)
    }
    val aartiPlayer = remember {
        MediaPlayer.create(context, R.raw.aarti_sound).apply {
            isLooping = true
        }
    }
    val musicPlayer = remember(context) {
        MediaPlayer.create(context, R.raw.aarti_sound).apply {
            isLooping = true
        }
    }
    var isPlaying by remember {
        mutableStateOf(false)
    }
    // ------------------------------------------------
    // ACTIVE BUTTON MODE
    // ------------------------------------------------
    var activeMode by remember {
        mutableStateOf(TempleMode.NONE)
    }
    // ------------------------------------------------
    // FLOWER STATES
    // ------------------------------------------------
    var flowers by remember {
        mutableStateOf<List<FlowerParticle>>(emptyList())
    }
    var particleId by remember { mutableIntStateOf(0) }

    // ------------------------------------------------
    // BELL ANIMATION
    // ------------------------------------------------

    val leftBellRotation = remember { Animatable(0f) }
    val rightBellRotation = remember { Animatable(0f) }

    var isAartiRunning by remember {
        mutableStateOf(false)
    }
    // ------------------------------------------------
    // THALI ANIMATION
    // ------------------------------------------------
    var thaliX by remember {
        mutableFloatStateOf(0f)
    }

    var thaliY by remember {
        mutableFloatStateOf(0f)
    }
    // ------------------------------------------------
    // JOBS
    // ------------------------------------------------

    var flowerJob by remember {
        mutableStateOf<Job?>(null)
    }
    var aartiJob by remember {
        mutableStateOf<Job?>(null)
    }
    var shankhJob by remember {
        mutableStateOf<Job?>(null)
    }
    var leftBellJob by remember {
        mutableStateOf<Job?>(null)
    }
    var rightBellJob by remember {
        mutableStateOf<Job?>(null)
    }
    var leftBellTapJob by remember {
        mutableStateOf<Job?>(null)
    }
    var rightBellTapJob by remember {
        mutableStateOf<Job?>(null)
    }
    var modeTransitionJob by remember {
        mutableStateOf<Job?>(null)
    }
    // ------------------------------------------------
    // STOP ALL ACTIVE FUNCTIONALITIES
    // ------------------------------------------------

    suspend fun stopAllModes() {
        // Stop all animation jobs

        flowerJob?.cancel()
        flowerJob = null

        aartiJob?.cancel()
        aartiJob = null

        shankhJob?.cancel()
        shankhJob = null

        leftBellJob?.cancel()
        leftBellJob = null

        rightBellJob?.cancel()
        rightBellJob = null

        leftBellTapJob?.cancel()
        leftBellTapJob = null

        rightBellTapJob?.cancel()
        rightBellTapJob = null

        // Remove existing flowers

        flowers = emptyList()

        // Stop Aarti sound

        if (aartiPlayer.isPlaying) {
            aartiPlayer.pause()
        }
        aartiPlayer.seekTo(0)
        // Stop Music
        if (musicPlayer.isPlaying) {
            musicPlayer.pause()
        }
        musicPlayer.seekTo(0)

        // Stop Shankh
        if (shankhPlayer.isPlaying) {
            shankhPlayer.pause()
        }
        shankhPlayer.seekTo(0)

        // Stop Bell sound
        if (bellPlayer.isPlaying) {
            bellPlayer.pause()
        }
        bellPlayer.seekTo(0)

        // Reset bell positions
        coroutineScope {
            launch {
                leftBellRotation.animateTo(
                    0f,
                    tween(300, easing = FastOutSlowInEasing)
                )
            }
            launch {
                rightBellRotation.animateTo(
                    0f,
                    tween(300, easing = FastOutSlowInEasing)
                )
            }
        }

        // Move thali to original position
        val startX = thaliX
        val startY = thaliY

        val resetAnimation = Animatable(0f)
        resetAnimation.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 350,
                easing = FastOutSlowInEasing
            )
        ) {

            thaliX = startX * (1f - value)
            thaliY = startY * (1f - value)
        }

        thaliX = 0f
        thaliY = 0f
    }

    // ------------------------------------------------
    // START CONTINUOUS FLOWERS
    // Used by both Aarti and Flowers buttons
    // ------------------------------------------------

    fun startFlowerShower(
        mode: TempleMode,
        batchSize: Int,
        interval: Long
    ) {
        flowerJob?.cancel()
        flowerJob = scope.launch {
            while (activeMode == mode) {

                val newFlowers = List(batchSize) {

                    val size = Random.nextInt(18, 40).toFloat()

                    FlowerParticle(
                        id = particleId++,
                        startX = Random.nextFloat() *
                                (500 - size).coerceAtLeast(0f),
                        size = size,
                        duration = Random.nextInt(2500, 4500)
                    )
                }

                flowers = (flowers + newFlowers).takeLast(300)

                // Remove flowers after their animation finishes

                newFlowers.forEach { particle ->
                    launch {
                        delay(particle.duration.toLong())

                        flowers = flowers.filter {
                            it.id != particle.id
                        }
                    }
                }

                delay(interval)
            }
        }
    }

    // ------------------------------------------------
    // SELECT BUTTON / CHANGE ACTIVE MODE
    // ------------------------------------------------

    fun selectMode(requestedMode: TempleMode) {
        // Pressing the same button again turns it off
        val nextMode =
            if (activeMode == requestedMode) {
                TempleMode.NONE
            } else {
                requestedMode
            }

        // Update mode immediately
        activeMode = nextMode

        // Cancel previous transition
        modeTransitionJob?.cancel()
        modeTransitionJob = scope.launch {
            // Stop currently running functionality first
            stopAllModes()
            // Start only the selected functionality
            when (nextMode) {

                // ====================================
                // AARTI
                // ====================================

                TempleMode.AARTI -> {
                    // Start Aarti MP3
                    aartiPlayer.seekTo(0)
                    aartiPlayer.start()

                    // Start Aarti flower shower
                    startFlowerShower(
                        mode = TempleMode.AARTI,
                        batchSize = 8,
                        interval = 400
                    )

                    // Start left bell
                    leftBellJob = scope.launch {
                        animateBellContinuously(leftBellRotation)
                    }

                    // Start right bell
                    rightBellJob = scope.launch {
                        animateBellContinuously(rightBellRotation)
                    }

                    // Start thali animation
                    aartiJob = scope.launch {
                        // Move thali upward

                        val moveUp = Animatable(thaliY)
                        moveUp.animateTo(
                            targetValue = -150f,
                            animationSpec = tween(
                                durationMillis = 600,
                                easing = FastOutSlowInEasing
                            )
                        ) {
                            thaliY = value
                        }

                        // Circular movement
                        var currentAngle = 90.0

                        while (activeMode == TempleMode.AARTI) {

                            val startAngle = currentAngle
                            val endAngle = currentAngle + 360.0

                            val animation = Animatable(0f)

                            animation.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(
                                    durationMillis = 3000,
                                    easing = LinearEasing
                                )
                            ) {
                                val angle = Math.toRadians(
                                    startAngle +
                                            (endAngle - startAngle) * value
                                )

                                thaliX =
                                    (cos(angle) * 70f).toFloat()

                                thaliY =
                                    -150f +
                                            (sin(angle) * 35f).toFloat()
                            }
                            currentAngle = endAngle
                        }
                    }
                }

                // ====================================
                // FLOWERS
                // ====================================

                TempleMode.FLOWERS -> {

                    startFlowerShower(
                        mode = TempleMode.FLOWERS,
                        batchSize = 15,
                        interval = 400
                    )
                }

                // ====================================
                // MUSIC
                // ====================================

                TempleMode.MUSIC -> {

                    musicPlayer.seekTo(0)
                    musicPlayer.start()
                }

                // ====================================
                // SHANKH
                // ====================================

                TempleMode.SHANKH -> {

                    shankhPlayer.seekTo(0)
                    shankhPlayer.start()

                    // Automatically stop after 16 seconds

                    shankhJob = scope.launch {
                        delay(16_000)

                        if (activeMode == TempleMode.SHANKH) {

                            if (shankhPlayer.isPlaying) {
                                shankhPlayer.pause()
                            }
                            shankhPlayer.seekTo(0)

                            activeMode = TempleMode.NONE
                            shankhJob = null
                        }
                    }
                }

                // ====================================
                // NONE
                // ====================================

                TempleMode.NONE -> {
                    // Everything is already stopped
                }
            }
        }
    }

    // ------------------------------------------------
    // RELEASE MEDIA PLAYERS
    // ------------------------------------------------
    DisposableEffect(Unit) {

        onDispose {
            modeTransitionJob?.cancel()

            flowerJob?.cancel()
            aartiJob?.cancel()
            shankhJob?.cancel()

            leftBellJob?.cancel()
            rightBellJob?.cancel()

            leftBellTapJob?.cancel()
            rightBellTapJob?.cancel()

            bellPlayer.release()
            shankhPlayer.release()
            aartiPlayer.release()
            musicPlayer.release()
        }
    }

    // ------------------------------------------------
    // TEMPLE SCREEN
    // ------------------------------------------------

//    BoxWithConstraints(
//        modifier = Modifier
//            .fillMaxWidth()
//            .height(700.dp)
//            .clip(RoundedCornerShape(28.dp))
//    )
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val templeWidth = maxWidth.value
        val templeHeight = maxHeight.value

        val flowersList = listOf(
            R.drawable.marigold_petals,
            R.drawable.red_rose_petal,
            R.drawable.mixed_flower
        )

        // Temple Background
        Image(
            painter = painterResource(R.drawable.temple_banner),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.FillBounds
        )

//        BoxWithConstraints(
//            modifier = Modifier.fillMaxSize()
//        ){
// Calculate responsive horizontal padding
            val horizontalBellPadding = maxWidth * 0.05f

            // Left Bell
            Image(
                painter = painterResource(R.drawable.bell),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxHeight(0.50f)
                    .wrapContentHeight()
                    .padding(start = horizontalBellPadding, top = 20.dp)
                    .graphicsLayer {
                        rotationZ = leftBellRotation.value
                        transformOrigin = TransformOrigin(0.5f, 0f) // Swing from the top
                    }
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) {
                        if (bellPlayer.isPlaying) {
                            bellPlayer.pause()
                        }
                        bellPlayer.seekTo(0)
                        bellPlayer.start()

                        leftBellTapJob?.cancel()

                        leftBellTapJob = scope.launch {
                            animateBell(leftBellRotation)
                        }
                    }
            )


            // Right Bell
            Image(
                painter = painterResource(R.drawable.bell),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .fillMaxHeight(0.50f)
                    .wrapContentHeight()
                    .padding(end = horizontalBellPadding, top = 20.dp)
                    .graphicsLayer {
                        rotationZ = rightBellRotation.value
                        transformOrigin = TransformOrigin(0.5f, 0f) // Swing from the top
                    }
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) {
                        if (bellPlayer.isPlaying) {
                            bellPlayer.pause()
                        }
                        bellPlayer.seekTo(0)
                        bellPlayer.start()
                        rightBellTapJob?.cancel()

                        rightBellTapJob = scope.launch {
                            animateBell(rightBellRotation)
                        }
                    },
                contentScale = ContentScale.Fit
            )

      //  }

        // Deity Image
        Image(
            painter = painterResource(image),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.68f)
                .wrapContentHeight(),
            contentScale = ContentScale.Fit
        )
        // --------------------------------------------
        // FALLING FLOWERS
        // --------------------------------------------

        flowers.forEach { particle ->

            key(particle.id) {
                val yAnim = remember(particle.id) {
                    Animatable(-particle.size)
                }

                val xAnim = remember(particle.id) {
                    Animatable(particle.startX)
                }

                val drift = remember(particle.id) {
                    Random.nextFloat() * 80f - 40f
                }

                val rotation = remember(particle.id) {
                    Random.nextFloat() * 720f
                }

                // Select one flower image per particle

                val flowerRes = remember(particle.id) {
                    flowersList.random()
                }

                val targetX = (
                        particle.startX + drift
                        ).coerceIn(
                        0f,
                        (templeWidth - particle.size).coerceAtLeast(0f)
                    )

                val targetY = templeHeight + particle.size

                LaunchedEffect(particle.id) {

                    launch {
                        yAnim.animateTo(
                            targetValue = targetY,
                            animationSpec = tween(
                                durationMillis = particle.duration,
                                easing = LinearEasing
                            )
                        )
                    }

                    launch {
                        xAnim.animateTo(
                            targetValue = targetX,
                            //targetValue = particle.startX + drift,
                            animationSpec = tween(
                                durationMillis = particle.duration,
                                easing = LinearEasing
                            )
                        )
                    }
                }

                Image(
                    // painter = painterResource(id = flowerRes),
                    painter = painterResource(R.drawable.red_rose_petal),
                    contentDescription = null,
                    modifier = Modifier
                        .absoluteOffset(
                            x = xAnim.value.dp,
                            y = yAnim.value.dp
                        )
                        .size(particle.size.dp)
                        .graphicsLayer {
                            rotationZ = (yAnim.value / targetY) * rotation
                        }
                )
            }
        }

        // Left Floating Icons
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            TempleActions("Aarti",
                R.drawable.aarti,
                isSelected = activeMode == TempleMode.AARTI) {
                selectMode(TempleMode.AARTI)
            }
            TempleActions("Flowers",
                R.drawable.flowers,
                isSelected = activeMode == TempleMode.FLOWERS) {
                selectMode(TempleMode.FLOWERS)
            }
        }

        // Right Floating Icons
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(25.dp)
        ) {
            // TempleActions("Oil", R.drawable.oil)
            TempleActions("Shankh",
                R.drawable.shank,
                isSelected = activeMode == TempleMode.SHANKH
            ) {
                selectMode(TempleMode.SHANKH)
            }
            TempleActions("Music",
                R.drawable.music,
                isSelected = activeMode == TempleMode.MUSIC) {
                // play music
                selectMode(TempleMode.MUSIC)
            }
        }
        Box(
            modifier = Modifier
                .width(320.dp)
                .height(220.dp)
                 .align(Alignment.Center)
                .offset(y = 200.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(
                        x = thaliX.dp,
                        y = thaliY.dp
                    )
                    .size(170.dp)
            ) {

                // Pooja Thali
                Image(
                    painter = painterResource(R.drawable.pooja_thali),
                    contentDescription = "Pooja Thali",
                    modifier = Modifier.fillMaxSize()
                )
                // Diya flame
                FlameAnimation(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(
                            x = (-37).dp,
                            y = (-46).dp
                        )
                )
            }
        }
    }
}



suspend fun animateBellContinuously(
    rotation: Animatable<Float, AnimationVector1D>
) {

    while (true) {

        rotation.animateTo(30f, tween(700))
        rotation.animateTo(-30f, tween(700))

        rotation.animateTo(22f, tween(600))
        rotation.animateTo(-22f, tween(600))

        rotation.animateTo(15f, tween(500))
        rotation.animateTo(-15f, tween(500))

        rotation.animateTo(8f, tween(450))
        rotation.animateTo(-8f, tween(450))
    }
}

suspend fun animateBell(rotation: Animatable<Float, AnimationVector1D>) {

    rotation.animateTo(30f, tween(600))
    rotation.animateTo(-30f, tween(600))

    rotation.animateTo(22f, tween(500))
    rotation.animateTo(-22f, tween(500))

    rotation.animateTo(15f, tween(450))
    rotation.animateTo(-15f, tween(450))

    rotation.animateTo(8f, tween(400))
    rotation.animateTo(-8f, tween(400))

    rotation.animateTo(0f, tween(500))
}

@Composable
fun FlameAnimation(
    modifier: Modifier = Modifier
) {

    val infiniteTransition = rememberInfiniteTransition(
        label = "flame"
    )

    val scale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val rotation by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rotation"
    )

    Image(
        painter = painterResource(R.drawable.flame_image),
        contentDescription = null,
        modifier = modifier
            .size(24.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationZ = rotation
            }
    )
}
