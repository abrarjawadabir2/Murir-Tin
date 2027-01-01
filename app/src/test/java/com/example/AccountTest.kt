package com.example

import com.example.data.Account
import com.example.data.LoginResponse
import com.example.data.TransitApi
import com.example.data.UserRole
import org.junit.Assert.*
import org.junit.Test

class AccountTest {
    private val account = Account("account-1", "tester", "+8801700000001", "test@example.org",
        "Test Passenger", "passenger", phone_verified = true, email_verified = true)

    @Test fun mapsServerRoleAndVerifiedProfile() {
        val user = account.asUser()
        assertEquals(UserRole.PASSENGER, user.role)
        assertEquals(account.id, user.id)
        assertEquals(account.phone_number, user.phoneNumber)
    }

    @Test fun rejectsIncompleteOrUnknownAccounts() {
        for (invalid in listOf(account.copy(id = ""), account.copy(phone_verified = false),
            account.copy(email_verified = false), account.copy(role = "unexpected"))) {
            assertThrows(IllegalArgumentException::class.java) { invalid.asUser() }
        }
    }

    @Test fun loginResponseMustIncludeServerCredentialsAndAnAccount() {
        val adapter = TransitApi.moshi.adapter(LoginResponse::class.java)
        assertThrows(com.squareup.moshi.JsonDataException::class.java) { adapter.fromJson("{}") }
        val valid = LoginResponse(null, account, "access", "refresh", account.role, account.id)
        assertEquals(valid, adapter.fromJson(adapter.toJson(valid)))
    }
}
