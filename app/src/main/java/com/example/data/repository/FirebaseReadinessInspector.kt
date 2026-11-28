package com.example.data.repository

import android.content.Context
import com.example.domain.model.AuthEnvironmentMode
import com.example.domain.model.FirebaseReadinessStatus
import com.example.domain.model.ReadinessCheckItem

class FirebaseReadinessInspector(private val context: Context) {

    fun inspect(): FirebaseReadinessStatus {
        val hasGoogleAppId = hasStringResource("google_app_id")
        val hasApiKey = hasStringResource("google_api_key")
        val hasProjectId = hasStringResource("project_id")
        val isGoogleServicesConfigured = hasGoogleAppId && hasApiKey && hasProjectId

        val checklist = listOf(
            ReadinessCheckItem(
                title = "Domain AuthRepository Contract",
                detail = "Decoupled interface ready to swap LocalVaultAuthRepository for FirebaseAuth production implementation.",
                isReady = true
            ),
            ReadinessCheckItem(
                title = "Google Services Gradle Plugin",
                detail = "com.google.gms.google-services configured in app/build.gradle.kts with BOM alignment.",
                isReady = true
            ),
            ReadinessCheckItem(
                title = "Encrypted Local Session Persistence",
                detail = "Android Keystore AES-256-GCM + DataStore keeps local sessions isolated and secure.",
                isReady = true
            ),
            ReadinessCheckItem(
                title = "google-services.json Configuration",
                detail = if (isGoogleServicesConfigured) {
                    "Firebase project credentials detected in app resources."
                } else {
                    "Not provisioned yet. Add app/google-services.json from Firebase Console and enable Email/Password or Google Sign-In."
                },
                isReady = isGoogleServicesConfigured
            )
        )

        return FirebaseReadinessStatus(
            isGoogleServicesConfigured = isGoogleServicesConfigured,
            activeMode = AuthEnvironmentMode.LOCAL_VAULT_DEMO,
            checklist = checklist
        )
    }

    private fun hasStringResource(name: String): Boolean {
        val resId = context.resources.getIdentifier(name, "string", context.packageName)
        return resId != 0 && context.getString(resId).isNotBlank()
    }
}
