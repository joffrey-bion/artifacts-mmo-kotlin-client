package org.hildan.openapi.generator

import org.jetbrains.amper.plugins.Configurable

@Configurable
interface Settings {
    /** URL of the live OpenAPI spec downloaded by the `updateSpec` command. */
    val specUrl: String get() = "https://api.artifactsmmo.com/openapi.json"

    /** Base package of the generated Kotlin sources. */
    val basePackage: String get() = "org.hildan.artifactsmmo"

    /** Version of the Fabrikt CLI injected into the `generateSources` task's classpath. */
    val fabriktVersion: String get() = "30.0.0"

    /** Format key added to bare `type: number` fields of the spec so they match [numberType]. */
    val numberFormatKey: String get() = "bignum"

    /** FQCN of the Kotlin type generated for `type: number` fields. */
    val numberType: String get() = "com.ionspin.kotlin.bignum.decimal.BigDecimal"

    /** FQCN of the kotlinx.serialization serializer used for [numberType] fields. */
    val numberSerializer: String get() = "org.hildan.artifactsmmo.serialization.BigDecimalSerializer"
}
