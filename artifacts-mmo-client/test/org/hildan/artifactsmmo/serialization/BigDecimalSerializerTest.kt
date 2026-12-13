package org.hildan.artifactsmmo.serialization

import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class BigDecimalSerializerTest {
    @Serializable
    data class Wrapper(
        @Serializable(with = BigDecimalSerializer::class)
        val value: BigDecimal,
    )

    @Test
    fun decodesBareJsonNumber() {
        val wrapper = Json.decodeFromString<Wrapper>("""{"value": 1.5}""")
        assertEquals(BigDecimal.parseString("1.5"), wrapper.value)
    }

    @Test
    fun decodesQuotedJsonNumber() {
        val wrapper = Json.decodeFromString<Wrapper>("""{"value": "1.5"}""")
        assertEquals(BigDecimal.parseString("1.5"), wrapper.value)
    }

    @Test
    fun encodesAsBareJsonNumber() {
        val json = Json.encodeToString(Wrapper(BigDecimal.parseString("1.5")))
        assertEquals("""{"value":1.5}""", json)
    }
}
