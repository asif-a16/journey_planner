package journeyplan

import org.junit.Test
import kotlin.test.assertEquals

class RoutePlannerTest {

  val northernLine = Line("Northern")
  val victoriaLine = Line("Victoria")
  val centralLine = Line("Central")

  val highgate = Station("Highgate")
  val archway = Station("Archway")
  val tufnellPark = Station("Tufnell Park")
  val kentishTown = Station("Kentish Town")
  val camden = Station("Camden Town")
  val euston = Station("Euston")
  val warrenStreet = Station("Warren Street")
  val oxfordCircus = Station("Oxford Circus")
  val bondStreet = Station("Bond Street")

  val tufnellParkToHighgate =
    Route(
      listOf(
        Segment(tufnellPark, archway, northernLine, 3),
        Segment(archway, highgate, northernLine, 3)
      )
    )

  val highgateToOxfordCircus =
    Route(
      listOf(
        Segment(highgate, archway, northernLine, 3),
        Segment(archway, kentishTown, northernLine, 3),
        Segment(kentishTown, camden, northernLine, 3),
        Segment(camden, euston, northernLine, 3),
        Segment(euston, warrenStreet, victoriaLine, 3),
        Segment(warrenStreet, oxfordCircus, victoriaLine, 3)
      )
    )

  val camdenToBondStreet =
    Route(
      listOf(
        Segment(camden, euston, northernLine, 3),
        Segment(euston, warrenStreet, victoriaLine, 3),
        Segment(warrenStreet, oxfordCircus, victoriaLine, 3),
        Segment(oxfordCircus, bondStreet, centralLine, 2)
      )
    )

  @Test
  fun `can calculate number of changes`() {
    assertEquals(0, tufnellParkToHighgate.numChanges())
    assertEquals(1, highgateToOxfordCircus.numChanges())
    assertEquals(2, camdenToBondStreet.numChanges())
  }

  @Test
  fun `can calculate total duration`() {
    assertEquals(6, tufnellParkToHighgate.duration())
    assertEquals(18, highgateToOxfordCircus.duration())
    assertEquals(11, camdenToBondStreet.duration())
  }

  @Test
  fun `toString omits calling points`() {
    assertEquals(
      "  - Tufnell Park to Highgate via Northern Line (Time: 6 mins)",
      tufnellParkToHighgate.toString()
    )
  }

  @Test
  fun `toString shows changes`() {
    assertEquals(
      """
        
        Highgate to Oxford Circus
        
        Route 1 - 18 minutes, 1 changes:
          - Highgate to Euston via Northern Line (Time: 12 mins)
          - Euston to Oxford Circus via Victoria Line (Time: 6 mins)
        

      """.trimIndent(),
      routesToString(listOf(highgateToOxfordCircus))
    )
  }

  @Test
  fun `avoids stations`() {
    assertEquals(
      """
        
        North Acton to Westminster

        Route 1 - 30 minutes, 2 changes:
          - North Acton to Notting Hill Gate via Central Line (Time: 13 mins)
          - Notting Hill Gate to Earl's Court via District Southbound Line (Time: 7 mins)
          - Earl's Court to Westminster via District West/Eastbound Line (Time: 10 mins)
        
        Route 2 - 41 minutes, 1 changes:
          - North Acton to Notting Hill Gate via Central Line (Time: 13 mins)
          - Notting Hill Gate to Westminster via Circle Line (Time: 28 mins)
        

      """.trimIndent(),
      routesToString(
        londonUnderground().routesFrom(
          northActonStn,
          westminster,
          avoidStations = listOf(
            southKenStn
          )
        )
      )
    )

    assertEquals(
      """
        
        North Acton to Westminster

        Route 1 - 41 minutes, 1 changes:
          - North Acton to Notting Hill Gate via Central Line (Time: 13 mins)
          - Notting Hill Gate to Westminster via Circle Line (Time: 28 mins)
        

      """.trimIndent(),
      routesToString(
        londonUnderground().routesFrom(
          northActonStn,
          westminster,
          avoidStations = listOf(
            southKenStn,
            earlsCourtStn
          )
        )
      )
    )
  }

  @Test
  fun `orders by number of changes`() {
    assertEquals(
      """
        
        North Acton to Westminster
        
        Route 1 - 41 minutes, 1 changes:
          - North Acton to Notting Hill Gate via Central Line (Time: 13 mins)
          - Notting Hill Gate to Westminster via Circle Line (Time: 28 mins)
        
        Route 2 - 30 minutes, 2 changes:
          - North Acton to Notting Hill Gate via Central Line (Time: 13 mins)
          - Notting Hill Gate to Earl's Court via District Southbound Line (Time: 7 mins)
          - Earl's Court to Westminster via District West/Eastbound Line (Time: 10 mins)
        
        Route 3 - 38 minutes, 2 changes:
          - North Acton to Notting Hill Gate via Central Line (Time: 13 mins)
          - Notting Hill Gate to South Kensington via Circle Line (Time: 18 mins)
          - South Kensington to Westminster via District West/Eastbound Line (Time: 7 mins)
        
        Route 4 - 33 minutes, 3 changes:
          - North Acton to Notting Hill Gate via Central Line (Time: 13 mins)
          - Notting Hill Gate to Earl's Court via District Southbound Line (Time: 7 mins)
          - Earl's Court to South Kensington via District West/Eastbound Line (Time: 3 mins)
          - South Kensington to Westminster via Circle Line (Time: 10 mins)
        

      """.trimIndent(),
      routesToString(londonUnderground().routesFrom(northActonStn, westminster, { it.numChanges() }))
    )
  }

  @Test
  fun `handles finding route to self`() {
    assertEquals(
      "Route: Direct (no segments)\n".trimIndent(),
      routesToString(londonUnderground().routesFrom(southKenStn, southKenStn))
    )
  }

  @Test
  fun `handles destination station closed`() {
    southKenStn.close()
    assertEquals(
      "No routes found.".trimIndent(),
      routesToString(londonUnderground().routesFrom(northActonStn, southKenStn))
    )
    southKenStn.open()
  }

  @Test
  fun `closing and opening stations works`() {
    earlsCourtStn.close()
    assertEquals(
      """
        
        North Acton to Westminster

        Route 1 - 38 minutes, 2 changes:
          - North Acton to Notting Hill Gate via Central Line (Time: 13 mins)
          - Notting Hill Gate to South Kensington via Circle Line (Time: 18 mins)
          - South Kensington to Westminster via District West/Eastbound Line (Time: 7 mins)
        
        Route 2 - 41 minutes, 1 changes:
          - North Acton to Notting Hill Gate via Central Line (Time: 13 mins)
          - Notting Hill Gate to Westminster via Circle Line (Time: 28 mins)
        

      """.trimIndent(),
      routesToString(londonUnderground().routesFrom(northActonStn, westminster))
    )

    earlsCourtStn.open()
    assertEquals(
      """
        
        North Acton to Westminster

        Route 1 - 30 minutes, 2 changes:
          - North Acton to Notting Hill Gate via Central Line (Time: 13 mins)
          - Notting Hill Gate to Earl's Court via District Southbound Line (Time: 7 mins)
          - Earl's Court to Westminster via District West/Eastbound Line (Time: 10 mins)
        
        Route 2 - 33 minutes, 3 changes:
          - North Acton to Notting Hill Gate via Central Line (Time: 13 mins)
          - Notting Hill Gate to Earl's Court via District Southbound Line (Time: 7 mins)
          - Earl's Court to South Kensington via District West/Eastbound Line (Time: 3 mins)
          - South Kensington to Westminster via Circle Line (Time: 10 mins)
        
        Route 3 - 38 minutes, 2 changes:
          - North Acton to Notting Hill Gate via Central Line (Time: 13 mins)
          - Notting Hill Gate to South Kensington via Circle Line (Time: 18 mins)
          - South Kensington to Westminster via District West/Eastbound Line (Time: 7 mins)
        
        Route 4 - 41 minutes, 1 changes:
          - North Acton to Notting Hill Gate via Central Line (Time: 13 mins)
          - Notting Hill Gate to Westminster via Circle Line (Time: 28 mins)
        

      """.trimIndent(),
      routesToString(londonUnderground().routesFrom(northActonStn, westminster))
    )
  }
}
