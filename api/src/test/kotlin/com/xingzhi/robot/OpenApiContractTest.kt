package com.xingzhi.robot

import com.xingzhi.robot.infrastructure.Serializer
import com.xingzhi.robot.model.AssetInfoDto
import com.xingzhi.robot.model.AssetStatusDto
import com.xingzhi.robot.model.SearchInfoDto
import com.xingzhi.robot.model.ShelfInfoDtoResponse
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class OpenApiContractTest {
    private val json = Serializer.kotlinxSerializationJson

    @Test
    fun deserializesSearchInfoDtoAndIgnoresUnknownFields() {
        val raw = """
            {
              "total": 1,
              "extraField": "ignored",
              "list": [
                {
                  "ctrlNo": "1001",
                  "title": "Kotlin in Action",
                  "unknownNested": 123
                }
              ]
            }
        """.trimIndent()
        val parsed = json.decodeFromString<SearchInfoDto>(raw)
        assertEquals(1, parsed.total)
        assertEquals("1001", parsed.list?.single()?.ctrlNo)
    }

    @Test
    fun roundTripsAssetInfoDtoWithNumericStatusEnum() {
        for (status in AssetStatusDto.entries) {
            val raw = """
                {
                  "ctrlNo": "C001",
                  "assetNo": "C001-01",
                  "barcode": "B123456",
                  "lendable": true,
                  "status": ${status.value}
                }
            """.trimIndent()
            val decoded = json.decodeFromString<AssetInfoDto>(raw)
            assertEquals(status, decoded.status)
            assertEquals(true, decoded.lendable)
            val reencoded = json.encodeToString(decoded)
            assertTrue(reencoded.contains("\"status\":${status.value}"))
            assertEquals(decoded, json.decodeFromString<AssetInfoDto>(reencoded))
        }
    }

    @Test
    fun deserializesShelfInfoDtoResponse() {
        val raw = """
            {
              "success": true,
              "totalCount": 1,
              "result": {
                "shelfNo": "S-01-02",
                "uid": "E004010012345678",
                "name": "Row 1 Shelf 2",
                "navId": "nav-42"
              }
            }
        """.trimIndent()
        val response = json.decodeFromString<ShelfInfoDtoResponse>(raw)
        assertEquals(true, response.success)
        assertEquals(1, response.totalCount)
        val result = assertNotNull(response.result)
        assertEquals("S-01-02", result.shelfNo)
        assertEquals("E004010012345678", result.uid)
    }
}
