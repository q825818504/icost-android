package com.icost.android

import android.app.Application

class IcostApp : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: IcostApp
            private set
    }
}
