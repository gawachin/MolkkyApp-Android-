package com.example.molkky

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

// バナー広告用
@Composable
fun AdMobBannerView() {
    AndroidView(
        modifier = Modifier.fillMaxWidth().height(50.dp),
        factory = { context ->
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = "ca-app-pub-3940256099942544/6300978111" // テスト用バナーID
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}

// 全画面（インタースティシャル）広告を管理するクラス
class InterstitialAdHelper {
    private var mInterstitialAd: InterstitialAd? = null

    // 画面が開いた裏側で広告をロード（読み込み）しておく関数
    fun loadInterstitial(context: Context) {
        val adRequest = AdRequest.Builder().build()
        // テスト用インタースティシャルID
        InterstitialAd.load(context, "ca-app-pub-3940256099942544/1033173712", adRequest, object : InterstitialAdLoadCallback() {
            override fun onAdFailedToLoad(adError: LoadAdError) {
                mInterstitialAd = null
            }
            override fun onAdLoaded(interstitialAd: InterstitialAd) {
                mInterstitialAd = interstitialAd
            }
        })
    }

    // ボタンが押された時に広告を表示する関数
    fun showInterstitial(context: Context, onAdDismissed: () -> Unit) {
        if (mInterstitialAd != null) {
            // 広告が準備できていた場合
            mInterstitialAd?.fullScreenContentCallback = object: FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    mInterstitialAd = null
                    onAdDismissed() // 広告を閉じた「後」に、引数で渡された処理（画面遷移など）を実行する
                }
                override fun onAdFailedToShowFullScreenContent(p0: AdError) {
                    mInterstitialAd = null
                    onAdDismissed() // 失敗しても進行を妨げない
                }
            }
            mInterstitialAd?.show(context as Activity)
        } else {
            // まだ読み込めていなかったり、電波が悪かったりした場合は広告を出さずにそのまま進める
            onAdDismissed()
        }
    }
}