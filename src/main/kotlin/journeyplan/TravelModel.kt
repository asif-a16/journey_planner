package journeyplan

// Add your code for modelling public transport networks in this file.

class Station(val name: String) {
  override fun toString(): String = name
}

class Line(val name: String) {
  private var isSuspended: Boolean = false

  fun suspend() {
    isSuspended = true
  }

  fun resume() {
    isSuspended = false
  }

  fun isInService(): Boolean = !isSuspended
  override fun toString(): String = "$name Line"
}

class Segment(
  val stationA: Station,
  val stationB: Station,
  val linkLine: Line,
  val avgTime: Int
) {
  override fun toString(): String =
    "  - $stationA to $stationB via $linkLine (Time: $avgTime mins)"
}
