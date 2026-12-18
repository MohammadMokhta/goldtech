package com.goldtech.app.di

import android.content.Context
import androidx.room.Room
import com.goldtech.app.BuildConfig
import com.goldtech.app.core.network.DevelopmentOtpSender
import com.goldtech.app.core.network.OtpSender
import com.goldtech.app.core.network.SupabaseApi
import com.goldtech.app.core.network.SupabaseRemoteBackend
import com.goldtech.app.data.local.GoldTechDao
import com.goldtech.app.data.local.GoldTechDatabase
import com.goldtech.app.data.remote.ImageUploader
import com.goldtech.app.data.remote.MockPaymentGateway
import com.goldtech.app.data.repository.AddressRepositoryImpl
import com.goldtech.app.data.repository.AdminRepositoryImpl
import com.goldtech.app.data.repository.AuthRepositoryImpl
import com.goldtech.app.data.repository.CartRepositoryImpl
import com.goldtech.app.data.repository.MarketplaceRepositoryImpl
import com.goldtech.app.data.repository.NotificationRepositoryImpl
import com.goldtech.app.data.repository.OrderRepositoryImpl
import com.goldtech.app.data.repository.ProductRepositoryImpl
import com.goldtech.app.data.repository.ServiceRepositoryImpl
import com.goldtech.app.data.repository.TechnicianRepositoryImpl
import com.goldtech.app.domain.repository.AddressRepository
import com.goldtech.app.domain.repository.AdminRepository
import com.goldtech.app.domain.repository.AuthRepository
import com.goldtech.app.domain.repository.CartRepository
import com.goldtech.app.domain.repository.MarketplaceRepository
import com.goldtech.app.domain.repository.NotificationRepository
import com.goldtech.app.domain.repository.OrderRepository
import com.goldtech.app.domain.repository.PaymentGateway
import com.goldtech.app.domain.repository.ProductRepository
import com.goldtech.app.domain.repository.RemoteBackend
import com.goldtech.app.domain.repository.ServiceRepository
import com.goldtech.app.domain.repository.TechnicianRepository
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): GoldTechDatabase =
        Room.databaseBuilder(context, GoldTechDatabase::class.java, "goldtech.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    @Singleton
    fun provideDao(db: GoldTechDatabase): GoldTechDao = db.goldTechDao()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        val base = if (BuildConfig.SUPABASE_URL.startsWith("http")) {
            BuildConfig.SUPABASE_URL.trimEnd('/') + "/"
        } else {
            "https://example.invalid/"
        }
        val json = Json { ignoreUnknownKeys = true }
        return Retrofit.Builder()
            .baseUrl(base)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun provideSupabaseApi(retrofit: Retrofit): SupabaseApi = retrofit.create(SupabaseApi::class.java)

    @Provides
    @Singleton
    fun provideOtpSender(): OtpSender = DevelopmentOtpSender()

    @Provides
    @Singleton
    fun providePaymentGateway(): PaymentGateway = MockPaymentGateway()

    @Provides
    @Singleton
    fun provideRemoteBackend(impl: SupabaseRemoteBackend): RemoteBackend = impl
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
    @Binds @Singleton abstract fun bindProductRepository(impl: ProductRepositoryImpl): ProductRepository
    @Binds @Singleton abstract fun bindCartRepository(impl: CartRepositoryImpl): CartRepository
    @Binds @Singleton abstract fun bindOrderRepository(impl: OrderRepositoryImpl): OrderRepository
    @Binds @Singleton abstract fun bindServiceRepository(impl: ServiceRepositoryImpl): ServiceRepository
    @Binds @Singleton abstract fun bindTechnicianRepository(impl: TechnicianRepositoryImpl): TechnicianRepository
    @Binds @Singleton abstract fun bindMarketplaceRepository(impl: MarketplaceRepositoryImpl): MarketplaceRepository
    @Binds @Singleton abstract fun bindAddressRepository(impl: AddressRepositoryImpl): AddressRepository
    @Binds @Singleton abstract fun bindNotificationRepository(impl: NotificationRepositoryImpl): NotificationRepository
    @Binds @Singleton abstract fun bindAdminRepository(impl: AdminRepositoryImpl): AdminRepository
}
