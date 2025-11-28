package com.second.hand

import android.app.Application
import com.hjq.toast.Toaster
import com.second.hand.util.LocalStore

class MyApp : Application() {
    companion object {
        @Volatile
        lateinit var INSTANCE: MyApp
    }

    override fun onCreate() {
        super.onCreate()
        INSTANCE = this
        LocalStore.init(this)
        // 初始化 Toast 框架
        Toaster.init(this)
    }
}