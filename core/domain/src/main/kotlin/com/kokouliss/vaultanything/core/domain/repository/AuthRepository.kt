package com.kokouliss.vaultanything.core.domain.repository

import com.kokouliss.vaultanything.core.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    /** The signed-in user, or null when signed out. */
    val currentUser: Flow<User?>

    /**
     * [idToken] is the Google ID token the sign-in screen obtained from the system account picker.
     * Returns false when the token was rejected or the server could not be reached.
     */
    suspend fun signInWithGoogle(idToken: String): Boolean

    suspend fun signInWithEmail(email: String, password: String): EmailAuthResult

    /** Makes an email and password account named [name], signs in and emails a link to confirm the address. */
    suspend fun createAccount(name: String, email: String, password: String): EmailAuthResult

    /** Emails a link to choose a new password. Succeeds for unknown addresses too, so nobody can probe for accounts. */
    suspend fun sendPasswordReset(email: String): EmailAuthResult

    /** Emails the signed-in person a new link to confirm their address. */
    suspend fun sendVerificationEmail(): Boolean

    /** Asks the server whether the address was confirmed meanwhile, so invites by email show up without signing in again. */
    suspend fun refreshEmailVerification()

    /** Lets this device get the signed-in user's notifications. Call it on every start; it is cheap. */
    suspend fun registerDevice()

    /** Also stops this device getting the user's notifications. */
    suspend fun signOut()

    /**
     * Deletes the account for good: the user leaves every space (a space they own goes to its next
     * member, one with nobody else in it is deleted), their devices stop getting notifications and
     * the sign-in is removed. Items they added to shared spaces stay. [idToken] is a fresh Google
     * sign-in token, which Firebase asks for before it deletes an account. Returns false when the
     * server could not be reached or the token belongs to another account.
     */
    suspend fun deleteAccount(idToken: String): Boolean

    /** As [deleteAccount], for an email and password account: [password] confirms it is them. */
    suspend fun deleteAccountWithPassword(password: String): Boolean

    /**
     * Signs in again without leaving, with a fresh Google [idToken], so that the server takes the
     * next few minutes as a fresh sign-in: that is what replaces a forgotten PIN. False when the
     * token belongs to another account or the server could not be reached.
     */
    suspend fun confirmIdentity(idToken: String): Boolean

    /** As [confirmIdentity], for an email and password account. */
    suspend fun confirmIdentityWithPassword(password: String): Boolean

    /**
     * True right after a new Google account signs in, whose name came from Google: the person may
     * pick another one. Back to false once they save a name or [keepName].
     */
    val asksForName: Flow<Boolean>

    /**
     * Gives the signed-in person the [name] the others see, in every space they are in. Returns
     * false when the server could not be reached; the name then stays as it was.
     */
    suspend fun setName(name: String): Boolean

    /** The person keeps the name they have; [asksForName] stops asking. */
    fun keepName()

    /** The colour the signed-in person picked, as `#rrggbb`, or null for the app's own. Null while signed out. */
    val ownColor: Flow<String?>

    /**
     * Gives the signed-in person [color] (`#rrggbb`, or null for the app's own) on their phone and
     * next to their documents in every space they are in. Applied on the phone at once; synced later.
     */
    fun setOwnColor(color: String?)
}

enum class EmailAuthResult { Success, WrongCredentials, InvalidEmail, EmailInUse, WeakPassword, TooManyTries, NotEnabled, Failed }
