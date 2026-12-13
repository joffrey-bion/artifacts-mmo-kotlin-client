package org.hildan.artifactsmmo.playground

import org.hildan.artifactsmmo.client.ArtifactsMmoClient
import org.hildan.artifactsmmo.client.orThrow
import org.hildan.artifactsmmo.models.DestinationSchema

suspend fun main() {
    val token = System.getenv("ARTIFACTS_MMO_TOKEN") ?: error("ARTIFACTS_MMO_TOKEN environment variable is not set")
    val client = ArtifactsMmoClient(token)

    val characters = client.myCharacters.getMyCharacters().orThrow().data
    println(characters)

    val maps = client.maps.getAllMaps().orThrow().data
    println(maps)

    val lilya = characters.first()
    client.myCharacters.actionMove(
        destinationSchema = DestinationSchema(x = 1, y = 1, mapId = maps.first().mapId),
        name = lilya.name,
    ).orThrow()
}
