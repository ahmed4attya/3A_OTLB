package com.nebrasapps.otlb.di

import android.content.Context
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import com.nebrasapps.otlb.data.repository.AuthRepositoryImpl
import com.nebrasapps.otlb.data.repository.ChatRepositoryImpl
import com.nebrasapps.otlb.data.repository.LocationRepositoryImpl
import com.nebrasapps.otlb.data.repository.OrderRepositoryImpl
import com.nebrasapps.otlb.domain.repository.AuthRepository
import com.nebrasapps.otlb.domain.repository.ChatRepository
import com.nebrasapps.otlb.domain.repository.LocationRepository
import com.nebrasapps.otlb.domain.repository.OrderRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseDatabase(): FirebaseDatabase = FirebaseDatabase.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseStorage(): FirebaseStorage = FirebaseStorage.getInstance()

    @Provides
    @Singleton
    fun provideFusedLocationProviderClient(
        @ApplicationContext context: Context
    ): FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)

    @Provides
    @Singleton
    fun provideAuthRepository(
        auth: FirebaseAuth,
        db: FirebaseDatabase
    ): AuthRepository = AuthRepositoryImpl(auth, db)

    @Provides
    @Singleton
    fun provideChatRepository(
        db: FirebaseDatabase
    ): ChatRepository = ChatRepositoryImpl(db)

    @Provides
    @Singleton
    fun provideLocationRepository(
        fusedLocationClient: FusedLocationProviderClient,
        db: FirebaseDatabase
    ): LocationRepository = LocationRepositoryImpl(fusedLocationClient, db)

    @Provides
    @Singleton
    fun provideOrderRepository(
        db: FirebaseDatabase
    ): OrderRepository = OrderRepositoryImpl(db)
}
