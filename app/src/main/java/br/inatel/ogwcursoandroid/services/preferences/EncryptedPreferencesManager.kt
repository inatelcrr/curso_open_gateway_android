package br.inatel.ogwcursoandroid.services.preferences

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Log
import androidx.core.content.edit
import java.nio.charset.Charset
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "EncryptedPreferencesManager"

enum class EncryptedPreferenceKeys {
    IdToken,
    AccessToken,
    RefreshToken,
    RegistrationToken,
    TempPhoneNumber,

    AuthenticatedPhoneNumber,
    IsDeviceRegistered
}

@Singleton
class EncryptedPreferencesManager @Inject constructor(
    private val applicationContext: Context
) {
    private lateinit var sharedPreferences: SharedPreferences
    private val keyAlias = "br.inatel.ogwandroid_secret_key_alias"
    private val androidKeyStore = "AndroidKeyStore"
    private val encryptionTransformation = "AES/GCM/NoPadding"
    private val charSet = Charset.forName("UTF-8")

    private val GCM_IV_LENGTH = 12
    private val GCM_TAG_LENGTH = 128


    fun initialize() {
        this.sharedPreferences = applicationContext.getSharedPreferences(
            "secure_app_prefs",
            Context.MODE_PRIVATE
        )
        generateSecretKeyIfNeeded()
    }

    private fun generateSecretKeyIfNeeded() {
        val keyStore = KeyStore.getInstance(androidKeyStore)
        keyStore.load(null)

        if (!keyStore.containsAlias(keyAlias)) {
            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                androidKeyStore
            )
            val builder = KeyGenParameterSpec.Builder(
                keyAlias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256) // AES-256

            keyGenerator.init(builder.build())
            keyGenerator.generateKey()
        }
    }

    private fun getSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(androidKeyStore)
        keyStore.load(null)
        return keyStore.getKey(keyAlias, null) as SecretKey
    }

    fun saveValue(value: String, key: EncryptedPreferenceKeys): Boolean {
        try {
            val secretKey = getSecretKey()
            val cipher = Cipher.getInstance(encryptionTransformation)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)

            val iv = cipher.iv
            val encryptedValue = cipher.doFinal(value.toByteArray(charSet))

            val combined = ByteArray(GCM_IV_LENGTH + encryptedValue.size)
            System.arraycopy(iv, 0, combined, 0, GCM_IV_LENGTH)
            System.arraycopy(encryptedValue, 0, combined, GCM_IV_LENGTH, encryptedValue.size)

            val encryptedValueString = android.util.Base64.encodeToString(combined, android.util.Base64.DEFAULT)
            this.sharedPreferences.edit { putString(key.name, encryptedValueString) }
            return true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving value to encrypted preferences", e)
            return false
        }
    }

    fun getValue(key: EncryptedPreferenceKeys): String? {
        val encryptedValueString = this.sharedPreferences.getString(key.name, null) ?: return null
        try {
            val combined = android.util.Base64.decode(encryptedValueString, android.util.Base64.DEFAULT)

            val iv = ByteArray(GCM_IV_LENGTH)
            val encryptedValue = ByteArray(combined.size - GCM_IV_LENGTH)

            System.arraycopy(combined, 0, iv, 0, GCM_IV_LENGTH)
            System.arraycopy(combined, GCM_IV_LENGTH, encryptedValue, 0, encryptedValue.size)

            val secretKey = getSecretKey()
            val cipher = Cipher.getInstance(encryptionTransformation)
            val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)

            val decryptedValue = cipher.doFinal(encryptedValue)
            return String(decryptedValue, charSet)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting value from encrypted preferences", e)
            return null
        }
    }

    fun deleteValue(key: EncryptedPreferenceKeys) {
        this.sharedPreferences.edit { remove(key.name) }
    }

    fun clearEncryptedPreferenceKeys() {
        //Do not delete the phone number keys, it is necessary between sign in processes
        this.deleteValue(EncryptedPreferenceKeys.IdToken)
        this.deleteValue(EncryptedPreferenceKeys.AccessToken)
        this.deleteValue(EncryptedPreferenceKeys.RefreshToken)
        this.deleteValue(EncryptedPreferenceKeys.RegistrationToken)
        this.deleteValue(EncryptedPreferenceKeys.IsDeviceRegistered)
    }
}
