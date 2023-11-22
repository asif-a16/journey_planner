package journeyplan

// Add your code for the route planner in this file.

class SubwayMap(val segments: List<Segment>) {
  fun routesFrom(origin: Station, destination: Station): List<Route> {
    return findRoutes(origin, destination, mutableListOf())
  }

  private fun findRoutes(
    origin: Station,
    destination: Station,
    visited: MutableList<Station>
  ): List<Route> {
    if (origin == destination) {
      return listOf(Route(listOf()))
    }

    visited.add(origin)

    val routes = mutableListOf<Route>()

    for (segment in segments.filter {
      it.stationA == origin &&
        it.stationB !in visited
    }) {
      val subRoutes = findRoutes(
        segment.stationB,
        destination,
        visited.toMutableList()
      )

      for (subRoute in subRoutes) {
        val newRoute = Route(listOf(segment) + subRoute.segments)
        routes.add(newRoute)
      }
    }

    return routes
  }
}

object StnFac {
  private val stations = mutableMapOf<String, Station>()

  fun getStn(name: String): Station {
    return stations.getOrPut(name) { Station(name) }
  }
}

fun main() {
  println(londonUnderground().routesFrom(StnFac.getStn("South Kensington"), StnFac.getStn("Notting Hill Gate")))
}

class Route(val segments: List<Segment>)

fun londonUnderground(): SubwayMap {
  val centralLine = Line("Central")
  val piccadillyLine = Line("Piccadilly")
  val districtLine = Line("District")

  val southKenStn = StnFac.getStn("South Kensington")
  val nottingHillStn = StnFac.getStn("Notting Hill Gate")
  val northActonStn = StnFac.getStn("North Acton")
  val earlsCourtStn = StnFac.getStn("Earl's Court")

  val southKenToEarlsCourt = Segment(
    southKenStn,
    earlsCourtStn,
    districtLine,
    4
  )
  val earlsCourtToSouthKen = Segment(
    earlsCourtStn,
    southKenStn,
    districtLine,
    3
  )
  val earlsCourtToNottingHill = Segment(
    earlsCourtStn,
    nottingHillStn,
    districtLine,
    4
  )
  val nottingHillToEarlsCourt = Segment(
    nottingHillStn,
    earlsCourtStn,
    districtLine,
    7
  )
  val southKenToNottingHill = Segment(
    southKenStn,
    nottingHillStn,
    piccadillyLine,
    16
  )
  val nottingHillToSouthKen = Segment(
    nottingHillStn,
    southKenStn,
    piccadillyLine,
    18
  )
  val nottingHillToNorthActon = Segment(
    nottingHillStn,
    northActonStn,
    centralLine,
    14
  )
  val northActonToNottingHill = Segment(
    northActonStn,
    nottingHillStn,
    centralLine,
    13
  )

  return SubwayMap(
    listOf(
      southKenToEarlsCourt,
      earlsCourtToSouthKen,
      earlsCourtToNottingHill,
      nottingHillToEarlsCourt,
      southKenToNottingHill,
      nottingHillToSouthKen,
      nottingHillToNorthActon,
      northActonToNottingHill
    )
  )
}
