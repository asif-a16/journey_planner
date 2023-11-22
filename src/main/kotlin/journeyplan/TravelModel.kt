package journeyplan

// Add your code for modelling public transport networks in this file.

class Station(val name: String) {
  override fun toString(): String = name
}

class Line(val name: String) {
  override fun toString(): String = "$name Line"
}

class Segment(
  val stationA: Station,
  val stationB: Station,
  val linkLine: Line,
  val avgTime: Int
) {
  override fun toString(): String =
    "  Segment: $stationA to $stationB via $linkLine (Time: $avgTime mins)"
}
