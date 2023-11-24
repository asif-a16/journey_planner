package journeyplan

// Add your code for the route planner in this file.

class SubwayMap(val segments: List<Segment>) {
  fun routesFrom(
    origin: Station,
    destination: Station,
    sortCriteria: (Route) -> Int =
      { route -> route.segments.sumOf { it.avgTime } },
    avoidStations: List<Station> = listOf()
  ): List<Route> {
    val routes = findRoutes(origin, destination, mutableListOf(), avoidStations)
    return routes.sortedBy(sortCriteria)
  }

  private fun findRoutes(
    origin: Station,
    destination: Station,
    visited: MutableList<Station>,
    avoidStations: List<Station>,
    previousLine: Line? = null
  ): List<Route> {
    if (!destination.isOpen() || destination in avoidStations) {
      return listOf()
    }
    if (origin == destination) {
      return listOf(Route(listOf()))
    }

    visited.add(origin)

    val routes = mutableListOf<Route>()

    for (segment in segments.filter {
      it.stationA == origin && it.stationB !in
        visited && it.line.isInService()
    }) {

      val stationB = segment.stationB
      val nextSegments = segments.filter {
        it.stationA ==
          stationB && it.line.isInService()
      }
      // skips if station is closed or to be avoided
      if (!segment.stationA.isOpen() || (segment.stationA in avoidStations)
        && previousLine != null && previousLine != segment.line &&
        segment.stationA != destination
      ) {
        continue
      }

      if (stationB.isOpen() || nextSegments.any {
          it.line ==
            segment.line
        }
      ) {
        val subRoutes = findRoutes(
          stationB,
          destination,
          visited.toMutableList(),
          avoidStations,
          segment.line
        )
        for (subRoute in subRoutes) {
          val newRoute = Route(listOf(segment) + subRoute.segments)
          routes.add(newRoute)
        }
      }
    }

    return routes
  }
}

class Route(val segments: List<Segment>) {
  override fun toString(): String {
    if (segments.isEmpty()) {
      return "Direct route (no segments)"
    }

    val summarizedSegments = mutableListOf<String>()
    var currentSegment = segments[0]
    var totalTime = currentSegment.avgTime

    for (i in 1 until segments.size) {
      val nextSegment = segments[i]

      if (currentSegment.line == nextSegment.line &&
        nextSegment.stationA.isOpen()
      ) {
        totalTime += nextSegment.avgTime
      } else {
        summarizedSegments.add(
          "  - ${currentSegment.stationA} to" +
            " ${segments[i - 1].stationB} via ${currentSegment.line}" +
            " (Time: $totalTime mins)"
        )
        currentSegment = nextSegment
        totalTime = nextSegment.avgTime
      }
    }

    summarizedSegments.add(
      "  - ${currentSegment.stationA} to" +
        " ${segments.last().stationB} via ${currentSegment.line}" +
        " (Time: $totalTime mins)"
    )

    return summarizedSegments.joinToString(separator = "\n")
  }

  fun duration(): Int {
    var total = 0
    for (seg in segments) {
      total += seg.avgTime
    }
    return total
  }

  fun numChanges(): Int {
    return (segments.distinctBy { it.line }).size - 1
  }
}

fun routesToString(routes: List<Route>): String {
  if (routes.isEmpty()) {
    return "No routes found."
  }

  if (routes[0].segments.isEmpty()) {
    return "Route: Direct (no segments)"
  } else {
    var routeMsg = "\n${routes[0].segments[0].stationA} to" +
      " ${routes[0].segments.last().stationB}\n\n"
    for ((routeIndex, route) in routes.withIndex()) {
      routeMsg += "Route ${routeIndex + 1} - ${route.duration()} minutes," +
        " ${route.numChanges()} changes:\n$route\n\n"
    }

    return routeMsg
  }
}

fun main() {
  println(
    routesToString(
      londonUnderground().routesFrom(
        northActonStn,
        westminster,
        avoidStations = listOf(southKenStn)
      )
    )
  )
}

val centralLine = Line("Central")
val circleLine = Line("Circle")
val districtLineWE = Line("District West/Eastbound")
val districtLineS = Line("District Southbound")

val southKenStn = Station("South Kensington")
val highStKenStn = Station("High Street Kensington")
val nottingHillStn = Station("Notting Hill Gate")
val northActonStn = Station("North Acton")
val earlsCourtStn = Station("Earl's Court")
val westminster = Station("Westminster")

fun londonUnderground(): SubwayMap {

  val highStKenToEarlsCourt = Segment(
    highStKenStn,
    earlsCourtStn,
    districtLineS,
    3
  )
  val nottingHillToHighStKen = Segment(
    nottingHillStn,
    highStKenStn,
    districtLineS,
    4
  )
  val southKenToWestminsterC = Segment(
    southKenStn,
    westminster,
    circleLine,
    10
  )
  val southKenToWestminsterD = Segment(
    southKenStn,
    westminster,
    districtLineWE,
    7
  )
  val southKenToEarlsCourt = Segment(
    southKenStn,
    earlsCourtStn,
    districtLineWE,
    4
  )
  val earlsCourtToSouthKen = Segment(
    earlsCourtStn,
    southKenStn,
    districtLineWE,
    3
  )
  val earlsCourtToNottingHill = Segment(
    earlsCourtStn,
    nottingHillStn,
    districtLineWE,
    4
  )
  val southKenToNottingHill = Segment(
    southKenStn,
    nottingHillStn,
    circleLine,
    16
  )
  val nottingHillToSouthKen = Segment(
    nottingHillStn,
    southKenStn,
    circleLine,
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
      highStKenToEarlsCourt,
      nottingHillToHighStKen,
      southKenToNottingHill,
      nottingHillToSouthKen,
      nottingHillToNorthActon,
      northActonToNottingHill,
      southKenToWestminsterC,
      southKenToWestminsterD
    )
  )
}
