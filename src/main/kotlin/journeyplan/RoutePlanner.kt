package journeyplan

// Add your code for the route planner in this file.

class SubwayMap(val segments: List<Segment>)

object StnFac {
  private val stations = mutableMapOf<String, Station>()

  fun getStn(name: String): Station {
    return stations.getOrPut(name) { Station(name) }
  }
}

class Route(val segments: List<Segment>)

fun londonUnderground(): SubwayMap {
  val centralLine = Line("Central")
  val piccadillyLine = Line("Piccadilly")
  val districtLine = Line("District")

  val southKenStn = Station("South Kensington")
  val nottingHillStn = Station("Notting Hill Gate")
  val northActonStn = Station("North Acton")
  val earlsCourtStn = Station("Earl's Court")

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
