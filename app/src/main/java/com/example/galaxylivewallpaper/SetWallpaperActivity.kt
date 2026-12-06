package com.example.galaxylivewallpaper

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.Toast

/** 런처 아이콘을 누르면 라이브 배경화면 미리보기/적용 화면을 바로 엽니다. */
class SetWallpaperActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            val intent = Intent(android.app.WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                putExtra(
                    android.app.WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    ComponentName(this@SetWallpaperActivity, GalaxyWallpaperService::class.java)
                )
            }
            startActivity(intent)
        } catch (e: Exception) {
            try {
                startActivity(Intent(Intent.ACTION_SET_WALLPAPER))
            } catch (e2: Exception) {
                Toast.makeText(this, "배경화면 설정 화면을 열 수 없습니다.", Toast.LENGTH_LONG).show()
            }
        }
        finish()
    }
}
