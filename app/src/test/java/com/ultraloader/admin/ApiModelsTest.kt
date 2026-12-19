package com.ultraloader.admin

import com.google.gson.Gson
import com.ultraloader.admin.data.models.ActivationKeyDto
import com.ultraloader.admin.data.models.KeysListResponse
import com.ultraloader.admin.data.models.LoginResponse
import com.ultraloader.admin.data.models.PricingResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiModelsTest {
    private val gson = Gson()

    @Test
    fun loginResponseDeserializesToken() {
        val json = """{"ok":true,"token":"jwt_token_value"}"""
        val res = gson.fromJson(json, LoginResponse::class.java)
        assertTrue(res.ok)
        assertEquals("jwt_token_value", res.token)
    }

    @Test
    fun keysListDeserializesSnakeCaseFields() {
        val json = """
            {
              "keys": [
                {
                  "key_hint": "UL-SAMPLE-KEY",
                  "status": "ACTIVE",
                  "device_count": 1,
                  "max_devices": 2,
                  "paid_amount": 15.0,
                  "duration_days": 30,
                  "creator_type": "SUBADMIN",
                  "creator_username": "reseller1",
                  "owner_id": "sub_1",
                  "activated_at": "2026-01-01T00:00:00Z",
                  "expires_at": "2026-01-31T00:00:00Z"
                }
              ]
            }
        """.trimIndent()
        val res = gson.fromJson(json, KeysListResponse::class.java)
        assertEquals(1, res.keys.size)
        val key: ActivationKeyDto = res.keys.first()
        assertEquals("UL-SAMPLE-KEY", key.keyHint)
        assertEquals(1, key.deviceCount)
        assertEquals(2, key.maxDevices)
        assertEquals("reseller1", key.creatorUsername)
    }

    @Test
    fun pricingResponseDeserializesPlansAndRates() {
        val json = """
            {
              "plans": [{"id":"p1","name":"30 Days","durationDays":30,"price":10.0,"active":true}],
              "subadminRates": [{"subadmin_id":"s1","subadmin_username":"sub1","plan_id":"p1","plan_name":"30 Days","price":8.0,"active":true}]
            }
        """.trimIndent()
        val res = gson.fromJson(json, PricingResponse::class.java)
        assertEquals(1, res.plans.size)
        assertEquals(1, res.subadminRates.size)
        assertEquals(8.0, res.subadminRates.first().price, 0.001)
    }
}
