package com.example.siarab

import android.app.Application
import com.example.siarab.data.ServiceLocator

class SiarabApp : Application() {

    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}
