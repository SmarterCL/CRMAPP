package com.example.crmapp

import android.app.Application
import com.example.crmapp.data.di.AppContainer
import com.example.crmapp.data.di.DefaultAppContainer

class CrmApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
