package com.spm.weatherapp

import android.app.Application
import com.spm.weatherapp.di.appModule
import com.spm.weatherapp.di.daoModule
import com.spm.weatherapp.di.dataBaseModule
import com.spm.weatherapp.di.dataStoreModule
import com.spm.weatherapp.di.networkModule
import com.spm.weatherapp.di.repositoryModule
import com.spm.weatherapp.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class WeatherApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@WeatherApplication)
            modules(mutableListOf(
                viewModelModule,
                appModule,
                repositoryModule,
                dataStoreModule,
                networkModule,
                daoModule,
                dataBaseModule
            ))
        }
    }
}