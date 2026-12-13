package org.hildan.artifactsmmo.serialization

import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonUnquotedLiteral
import kotlinx.serialization.json.jsonPrimitive

/**
 * A kotlinx.serialization serializer for bignum's [BigDecimal] matching the Artifacts MMO wire format:
 * values are plain JSON numbers (e.g. `1.5`), and quoted strings are also accepted when decoding.
 *
 * The serializer shipped with bignum cannot be used here because it expects quoted strings, while the
 * API emits bare JSON numbers, which strict-mode JSON cannot decode as strings.
 */
object BigDecimalSerializer : KSerializer<BigDecimal> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("org.hildan.artifactsmmo.serialization.BigDecimal", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: BigDecimal) {
        if (encoder is JsonEncoder) {
            encoder.encodeJsonElement(JsonUnquotedLiteral(value.toString(10)))
        } else {
            encoder.encodeString(value.toString(10))
        }
    }

    override fun deserialize(decoder: Decoder): BigDecimal {
        val content = if (decoder is JsonDecoder) {
            decoder.decodeJsonElement().jsonPrimitive.content
        } else {
            decoder.decodeString()
        }
        return BigDecimal.parseString(content)
    }
}
