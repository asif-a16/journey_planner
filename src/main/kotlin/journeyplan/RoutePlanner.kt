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
    if (origin == destination) {
      return listOf(Route(listOf()))
    }

    visited.add(origin)

    val routes = mutableListOf<Route>()

    for (segment in segments.filter {
      it.stationA == origin && it.stationB !in
        visited && it.linkLine.isInService()
    }) {
      val stationB = segment.stationB
      val nextSegments = segments.filter {
        it.stationA ==
          stationB && it.linkLine.isInService()
      }

      if (stationB.isOpen() || nextSegments.any {
          it.linkLine ==
            segment.linkLine
        }
      ) {
        val subRoutes = findRoutes(
          stationB,
          destination,
          visited.toMutableList(),
          avoidStations,
          segment.linkLine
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
      return "Route: Direct (no segments)"
    }
    return segments.joinToString(separator = "\n") { it.toString() }
  }

  fun duration(): Int {
    var total = 0
    for (seg in segments) {
      total += seg.avgTime
    }
    return total
  }

  fun numChanges(): Int {
    return (segments.distinctBy { it.linkLine }).size - 1
  }
}

fun printRoutes(routes: List<Route>) {
  if (routes.isEmpty()) {
    println("No routes found.")
    return
  }

  if (routes[0].segments.isEmpty()) {
    println("Route: Direct (no segments)")
    return
  } else {
    println( // prints from origin station to destination station
      "\n${routes[0].segments[0].stationA} to" +
        " ${routes[0].segments.last().stationB}\n"
    )
  }

  for ((routeIndex, route) in routes.withIndex()) {
    println(
      "Route ${routeIndex + 1} - ${route.duration()} minutes," +
        " ${route.numChanges()} changes:\n$route\n"
    )
  }
}

fun main() {
  highStKenStn.close()
  printRoutes(
    londonUnderground().routesFrom(
      northActonStn,
      westminster,
    )
  )
}

val centralLine = Line("Central")
val circleLine = Line("Circle")
val districtLineW = Line("District Westbound")
val districtLineE = Line("District Eastbound")
val districtLineS = Line("District Southbound")

val southKenStn = Station(
  "South Kensington",
  listOf(circleLine, districtLineE, districtLineW)
)
val highStKenStn = Station(
  "High Street Kensington",
  listOf(districtLineS)
)
val nottingHillStn = Station(
  "Notting Hill Gate",
  listOf(centralLine, districtLineS)
)
val northActonStn = Station(
  "North Acton",
  listOf(centralLine)
)
val earlsCourtStn = Station(
  "Earl's Court",
  listOf(districtLineS, districtLineE, districtLineW)
)
val westminster = Station(
  "Westminster",
  listOf(circleLine, districtLineW, districtLineE)
)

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
    districtLineE,
    7
  )
  val southKenToEarlsCourt = Segment(
    southKenStn,
    earlsCourtStn,
    districtLineW,
    4
  )
  val earlsCourtToSouthKen = Segment(
    earlsCourtStn,
    southKenStn,
    districtLineE,
    3
  )
  val earlsCourtToNottingHill = Segment(
    earlsCourtStn,
    nottingHillStn,
    districtLineE,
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
