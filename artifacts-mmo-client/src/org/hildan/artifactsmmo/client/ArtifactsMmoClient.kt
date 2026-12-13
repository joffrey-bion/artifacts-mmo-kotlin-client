package org.hildan.artifactsmmo.client

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.bearerAuth
import io.ktor.serialization.kotlinx.json.json
import kotlin.getValue

class ArtifactsMmoClient(
    private val token: String,
    private val baseUrl: String = "https://api.artifactsmmo.com/",
) {
    private val httpClient: HttpClient = HttpClient() {
        install(ContentNegotiation) {
            json()
        }
        defaultRequest {
            bearerAuth(token)
            url(baseUrl)
        }
    }

    val accounts: AccountsClient by lazy { AccountsClient(httpClient) }
    val achievements: AchievementsClient by lazy { AchievementsClient(httpClient) }
    val badges: BadgesClient by lazy { BadgesClient(httpClient) }
    val characters: CharactersClient by lazy { CharactersClient(httpClient) }
    val effects: EffectsClient by lazy { EffectsClient(httpClient) }
    val events: EventsClient by lazy { EventsClient(httpClient) }
    val gameAssistant: GameAssistantClient by lazy { GameAssistantClient(httpClient) }
    val gemsShop: GemsShopClient by lazy { GemsShopClient(httpClient) }
    val grandExchange: GrandExchangeClient by lazy { GrandExchangeClient(httpClient) }
    val items: ItemsClient by lazy { ItemsClient(httpClient) }
    val leaderboard: LeaderboardClient by lazy { LeaderboardClient(httpClient) }
    val maps: MapsClient by lazy { MapsClient(httpClient) }
    val monsters: MonstersClient by lazy { MonstersClient(httpClient) }
    val myAccount: MyAccountClient by lazy { MyAccountClient(httpClient) }
    val myCharacters: MyCharactersClient by lazy { MyCharactersClient(httpClient) }
    val npcs: NPCsClient by lazy { NPCsClient(httpClient) }
    val raids: RaidsClient by lazy { RaidsClient(httpClient) }
    val resources: ResourcesClient by lazy { ResourcesClient(httpClient) }
    val seasonalOfferings: SeasonalOfferingsClient by lazy { SeasonalOfferingsClient(httpClient) }
    val seasonRewards: SeasonRewardsClient by lazy { SeasonRewardsClient(httpClient) }
    val serverDetails: ServerDetailsClient by lazy { ServerDetailsClient(httpClient) }
    val simulation: SimulationClient by lazy { SimulationClient(httpClient) }
    val skins: SkinsClient by lazy { SkinsClient(httpClient) }
    val tasks: TasksClient by lazy { TasksClient(httpClient) }
}
