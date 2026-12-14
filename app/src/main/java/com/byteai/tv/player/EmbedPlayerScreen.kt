package com.byteai.tv.player

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay

/**
 * WebView player for embed pages (Trans7, TransTV, SCTV, detik, etc).
 *
 * This screen intentionally does NOT try to auto-start playback: the embed page owns
 * its own player and Play button. We only enable normal WebView playback and provide a
 * D-pad-reachable mute/unmute button that starts muted.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun EmbedPlayerScreen(
    embedUrl: String,
    modifier: Modifier = Modifier,
    onUserInteraction: (() -> Unit)? = null
) {
    val context = LocalContext.current

    var muted by remember { mutableStateOf(true) }
    var controlsVisible by remember { mutableStateOf(true) }
    val muteFocus = remember { FocusRequester() }

    LaunchedEffect(controlsVisible, muted) {
        if (controlsVisible) {
            delay(3500)
            controlsVisible = false
        }
    }

    val webView = remember(embedUrl) {
        WebView(context).apply {
            setBackgroundColor(Color.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            settings.setSupportZoom(false)
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )

            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String?) {
                    super.onPageFinished(view, url)
                    // 16:9 @ width:100% players overflow taller-than-16:9 screens
                    // and crop; shrink the player to fit (retry: players inject async).
                    applyVideoFitToScreen(view)
                    view.postDelayed({ applyVideoFitToScreen(view) }, 1500)
                    view.postDelayed({ applyVideoFitToScreen(view) }, 4000)
                }
            }
            webChromeClient = FullscreenWebChromeClient(this)
            loadUrl(embedUrl)
        }
    }

    // Note: orientation/immersive are owned by MainActivity's DisposableEffect(playing).
    DisposableEffect(webView) {
        onDispose {
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView.destroy()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ComposeColor.Black)
            .clickable {
                controlsVisible = true
                onUserInteraction?.invoke()
            }
    ) {
        AndroidView(
            factory = { ctx ->
                FrameLayout(ctx).apply {
                    setBackgroundColor(Color.BLACK)
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setOnTouchListener { _, event ->
                        if (event.action == android.view.MotionEvent.ACTION_DOWN ||
                            event.action == android.view.MotionEvent.ACTION_MOVE
                        ) {
                            onUserInteraction?.invoke()
                        }
                        false // never consume: the WebView keeps handling touches
                    }
                    addView(
                        webView,
                        FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    )
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .onPreviewKeyEventCompat(onUserInteraction)
        )

        androidx.compose.animation.AnimatedVisibility(
            visible = controlsVisible,
            enter = androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.fadeOut(),
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
        ) {
            MuteButton(
                muted = muted,
                focusRequester = muteFocus,
                onInteraction = { controlsVisible = true },
                onClick = {
                    muted = !muted
                    setWebViewMuted(webView, muted)
                }
            )
        }
    }
}

@Composable
private fun MuteButton(
    muted: Boolean,
    focusRequester: FocusRequester,
    onInteraction: () -> Unit,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(if (muted) ComposeColor(0xCC000000) else ComposeColor(0xCC1E3A1E))
            .border(2.dp, ComposeColor(0xFF02DEEF), CircleShape)
            .focusRequester(focusRequester)
            .focusable()
            .clickable { onInteraction(); onClick() }
            .onKeyEvent { event ->
                onInteraction()
                if (event.type == KeyEventType.KeyUp &&
                    (event.key == Key.Enter || event.key == Key.DirectionCenter)
                ) {
                    onClick()
                    true
                } else false
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (muted) "🔇" else "🔊",
            fontSize = 24.sp,
            color = ComposeColor.White
        )
    }
}

private fun setWebViewMuted(webView: WebView, muted: Boolean) {
    val js = if (muted) {
        "document.querySelectorAll('video,audio').forEach(function(e){e.muted=true;});"
    } else {
        "document.querySelectorAll('video,audio').forEach(function(e){e.muted=false;e.volume=1.0;});"
    }
    webView.evaluateJavascript(js, null)
}

/**
 * Force the biggest embed player surface into a fitted 16:9 box so no part of
 * the picture is cropped.
 *
 * Embed players (JW Player aspectratio:'16:9', width:'100%') size themselves to
 * the width of their container. On screens taller than 16:9 (19.5:9/20:9 phones
 * in landscape) that makes the box taller than the viewport and the top/bottom
 * of the picture falls off-screen.
 *
 * For RCTI+ the visible picture lives inside a cross-origin iframe
 * (embed.rctiplus.com) that this wrapper page (sindikasi) cannot inspect, and
 * the iframe itself fills the wrapper viewport, so shrink-only-if-overflowing
 * logic never fires. The fix therefore always constrains the largest
 * iframe/video element to a centered letterboxed 16:9 box; the inner player
 * then renders its full 16:9 picture inside that box. On true 16:9 screens the
 * fitted box equals the full screen. Delayed retries (callers postDelayed at
 * 1500/4000ms) cover players that inject their DOM after page finish, and a
 * resize listener keeps the fit correct across orientation changes. Shared
 * with RctiBrowserScreen (same package).
 */
internal fun applyVideoFitToScreen(webView: WebView) {
    runCatching {
        webView.evaluateJavascript(
            """
            (function(){
              try{
                var vw=window.innerWidth, vh=window.innerHeight;
                if(!vw||!vh) return;
                var s=document.querySelector('style#byte-tv-fit');
                if(!s){
                  s=document.createElement('style');
                  s.id='byte-tv-fit';
                  s.textContent='html,body{background:#000 !important;margin:0 !important;padding:0 !important;overflow:hidden !important;}';
                  (document.head||document.documentElement).appendChild(s);
                }
                var els=document.querySelectorAll('iframe,video');
                var best=null, bestArea=0;
                for(var i=0;i<els.length;i++){
                  var r=els[i].getBoundingClientRect();
                  if(r.width<200||r.height<100) continue;
                  var area=r.width*r.height;
                  if(area>bestArea){bestArea=area;best=els[i];}
                }
                if(!best) return;
                var applyFit=function(){
                  var w=Math.min(vw, Math.floor(vh*16/9));
                  var h=Math.floor(w*9/16);
                  best.style.width=w+'px';
                  best.style.height=h+'px';
                  best.style.maxWidth='none';
                  best.style.maxHeight='none';
                  best.style.position='absolute';
                  best.style.left=Math.max(0,Math.floor((vw-w)/2))+'px';
                  best.style.top=Math.max(0,Math.floor((vh-h)/2))+'px';
                  best.style.zIndex='2147483647';
                };
                applyFit();
                if(!best.getAttribute('data-byte-fit')){
                  best.setAttribute('data-byte-fit','1');
                  window.addEventListener('resize',function(){
                    vw=window.innerWidth; vh=window.innerHeight;
                    applyFit();
                  });
                }
              }catch(e){}
            })();
            """.trimIndent(),
            null
        )
    }
}

private class FullscreenWebChromeClient(private val webView: WebView) : WebChromeClient() {
    private var customView: View? = null
    private var callback: CustomViewCallback? = null

    override fun onShowCustomView(view: View?, customCallback: CustomViewCallback?) {
        if (customView != null) {
            customCallback?.onCustomViewHidden()
            return
        }
        customView = view
        callback = customCallback
        view?.let {
            it.setBackgroundColor(Color.BLACK)
            (webView.parent as? ViewGroup)?.addView(
                it,
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
        }
        (webView.context as? Activity)?.let { goImmersive(it) }
    }

    override fun onHideCustomView() {
        customView?.let { (webView.parent as? ViewGroup)?.removeView(it) }
        customView = null
        callback?.onCustomViewHidden()
        callback = null
    }
}

private fun goImmersive(activity: Activity) {
    WindowCompat.setDecorFitsSystemWindows(activity.window, false)
    WindowInsetsControllerCompat(activity.window, activity.window.decorView).apply {
        hide(WindowInsetsCompat.Type.systemBars())
        systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}

private fun exitImmersive(activity: Activity) {
    WindowCompat.setDecorFitsSystemWindows(activity.window, true)
    WindowInsetsControllerCompat(activity.window, activity.window.decorView).show(
        WindowInsetsCompat.Type.systemBars()
    )
}