package com.spm.weatherapp.di

import androidx.credentials.CredentialManager
import com.spm.weatherapp.MainViewModel
import com.spm.weatherapp.api.NetworkService
import com.spm.weatherapp.credential.AccountManager
import com.spm.weatherapp.provider.AuthProvider
import com.spm.weatherapp.provider.AuthProviderImpl
import com.spm.weatherapp.repository.AuthRepository
import com.spm.weatherapp.repository.AuthRepositoryImpl
import com.spm.weatherapp.repository.UserRepository
import com.spm.weatherapp.repository.UserRepositoryImpl
import com.spm.weatherapp.storage.KeyValueStorage
import com.spm.weatherapp.storage.PreferenceStorage
import com.spm.weatherapp.util.LoginUseCase
import com.spm.weatherapp.viewmodel.HomeViewModel
import com.spm.weatherapp.viewmodel.LoginViewModel
import kotlinx.coroutines.Dispatchers
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::MainViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::HomeViewModel)

    factory { LoginUseCase(get(), get(), get()) }
}
val repositoryModule = module {
    single(named("IODispatcher")) { Dispatchers.IO }
    single<AuthProvider> { AuthProviderImpl(get()) }
    single<AuthRepository> {
        AuthRepositoryImpl(
            get(), get(named("IODispatcher"))
        )
    }
    single<UserRepository>{ UserRepositoryImpl(get(),get(named("IODispatcher"))) }
}

val networkModule = module {
    single(named("HttpLoggerInterceptor")) { provideLoggerInterceptor() }
    single(named("AuthInterceptor")) { provideAuthInterceptor(get()) }
    single(named("DefaultHttpClient")) {
        provideHttpClient(
            authInterceptor = get(named("AuthInterceptor")),
            loggingInterceptor = get(named("HttpLoggerInterceptor"))
        )
    }
    single<NetworkService> { provideApi(get(named("DefaultHttpClient"))) }
}

val dataStoreModule = module {
    single<KeyValueStorage> { PreferenceStorage(get()) }
}

val appModule = module {
    single<CredentialManager> { CredentialManager.create(androidContext()) }
    single<AccountManager> { AccountManager(get(), get(), get()) }
}
val dataBaseModule = module {
    factory {
        provideWeatherAppDatabase(get())
    }
}

val daoModule = module {
    single { provideUserDao(get()) }
}

