
package com.riponlight.exclusive

import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback

class MainActivity : ComponentActivity() {

    private lateinit var webView: WebView
    private lateinit var progress: ProgressBar
    private lateinit var splash: FrameLayout

    private val ivory = Color.rgb(250, 247, 240)
    private val gold = Color.rgb(190, 151, 82)
    private val darkGold = Color.rgb(125, 94, 45)

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = ivory
        window.navigationBarColor = ivory
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        val root = FrameLayout(this)

        // Website WebView
        webView = WebView(this).apply {
            setBackgroundColor(Color.WHITE)

            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true

            webViewClient = object : WebViewClient() {

                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest
                ): Boolean {
                    val uri = request.url
                    val host = uri.host.orEmpty()

                    if (
                        uri.scheme == "https" &&
                        (host == "riponlight.com" ||
                         host.endsWith(".riponlight.com"))
                    ) {
                        return false
                    }

                    return try {
                        if (uri.scheme in listOf(
                                "https", "http", "tel", "mailto"
                            )
                        ) {
                            startActivity(Intent(Intent.ACTION_VIEW, uri))
                        }
                        true
                    } catch (_: Exception) {
                        true
                    }
                }

                override fun onPageFinished(
                    view: WebView?,
                    url: String?
                ) {
                    hideSplash()
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        hideSplash()
                    }
                }
            }
        }

        root.addView(
            webView,
            FrameLayout.LayoutParams(-1, -1)
        )

        // Gold loading line
        progress = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
            progressTintList = ColorStateList.valueOf(gold)
            progressBackgroundTintList =
                ColorStateList.valueOf(ivory)
        }

        root.addView(
            progress,
            FrameLayout.LayoutParams(
                -1,
                dp(3),
                Gravity.TOP
            )
        )

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(
                view: WebView?,
                newProgress: Int
            ) {
                progress.progress = newProgress
                progress.visibility =
                    if (newProgress >= 100) View.GONE else View.VISIBLE
            }
        }

        // Premium Splash Screen
        splash = FrameLayout(this).apply {
            setBackgroundColor(ivory)
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(20), dp(24), dp(20))
        }

        // Original shop logo
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.ripon_light_logo)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        content.addView(
            logo,
            LinearLayout.LayoutParams(
                dp(125),
                dp(125)
            ).apply {
                bottomMargin = dp(20)
            }
        )

        // Brand name
        val brand = TextView(this).apply {
            text = "RIPON LIGHT EXCLUSIVE"
            textSize = 21f
            setTextColor(darkGold)
            gravity = Gravity.CENTER
            letterSpacing = 0.09f
            typeface = android.graphics.Typeface.create(
                "serif",
                android.graphics.Typeface.BOLD
            )
        }

        content.addView(
            brand,
            LinearLayout.LayoutParams(
                -1,
                -2
            )
        )

        // Brand tagline
        val tagline = TextView(this).apply {
            text = "PREMIUM LIGHTING & MODERN LIVING"
            textSize = 10f
            setTextColor(Color.rgb(145, 130, 105))
            gravity = Gravity.CENTER
            letterSpacing = 0.12f
        }

        content.addView(
            tagline,
            LinearLayout.LayoutParams(
                -1,
                -2
            ).apply {
                topMargin = dp(12)
                bottomMargin = dp(28)
            }
        )

        // Gold loading bar
        val loading = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            isIndeterminate = true
            indeterminateTintList =
                ColorStateList.valueOf(gold)
        }

        content.addView(
            loading,
            LinearLayout.LayoutParams(
                dp(155),
                dp(4)
            )
        )

        val loadingText = TextView(this).apply {
            text = "WELCOME TO RIPON LIGHT"
            textSize = 9f
            setTextColor(darkGold)
            gravity = Gravity.CENTER
            letterSpacing = 0.14f
        }

        content.addView(
            loadingText,
            LinearLayout.LayoutParams(
                -1,
                -2
            ).apply {
                topMargin = dp(16)
            }
        )

        splash.addView(
            content,
            FrameLayout.LayoutParams(
                -1,
                -2,
                Gravity.CENTER
            )
        )

        root.addView(
            splash,
            FrameLayout.LayoutParams(-1, -1)
        )

        setContentView(root)

        if (savedInstanceState == null) {
            webView.loadUrl("https://riponlight.com/")
        } else {
            webView.restoreState(savedInstanceState)
        }

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (webView.canGoBack()) {
                        webView.goBack()
                    } else {
                        finish()
                    }
                }
            }
        )
    }

    private fun hideSplash() {
        if (::splash.isInitialized &&
            splash.visibility == View.VISIBLE
        ) {
            splash.animate()
                .alpha(0f)
                .setDuration(350)
                .withEndAction {
                    splash.visibility = View.GONE
                }
                .start()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        webView.stopLoading()
        webView.removeAllViews()
        webView.destroy()
        super.onDestroy()
    }
}
