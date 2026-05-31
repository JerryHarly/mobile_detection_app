package com.example.citrus.data.model

import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName

@IgnoreExtraProperties
data class ProfileState(
    val name: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val photoUri: String? = null,
    
    @get:PropertyName("isLoading")
    @set:PropertyName("isLoading")
    var isLoading: Boolean = true,
    
    val isGoogleUser: Boolean = false,
    val isLocationEnabled: Boolean = false
)
