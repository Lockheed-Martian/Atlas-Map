package app.vela.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

private val ink = SolidColor(Color.Black)

private fun ImageVector.Builder.line(data: String, width: Float = 2f) {
    addPath(
        pathData = addPathNodes(data), stroke = ink, strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
    )
}

private fun ImageVector.Builder.fill(data: String) {
    addPath(pathData = addPathNodes(data), fill = ink, pathFillType = PathFillType.EvenOdd)
}

private fun circle(x: Float, y: Float, radius: Float): String =
    "M${x - radius} $y a$radius $radius 0 1 0 ${radius * 2} 0 a$radius $radius 0 1 0 ${-radius * 2} 0Z"

/**
 * Atlas artwork on a 24-unit grid. The existing lazy properties cache the finished
 * vectors, including their directionality. The caller provides the tint and label.
 */
internal fun atlasSymbol(name: String, autoMirror: Boolean, outlined: Boolean): ImageVector? {
    val builder = ImageVector.Builder(
        name = "Atlas.$name", defaultWidth = 24.dp, defaultHeight = 24.dp,
        viewportWidth = 24f, viewportHeight = 24f, autoMirror = autoMirror,
    )
    builder.apply {
        when (name) {
            "Map" -> if (outlined) {
                line("M2 6L8.5 2.8L15.5 6L22 2.8V18L15.5 21.2L8.5 18L2 21.2Z M8.5 3V18 M15.5 6V21", 1.85f)
            } else {
                fill("M1.2 6.4Q1.2 5.5 2 5.1L7.5 2.3V18.3L2.5 20.9Q1.2 21.5 1.2 20Z " +
                    "M9 2.3L15 5.5V21.7L9 18.3Z M16.5 5.5L21.5 2.9Q22.8 2.3 22.8 3.8V17.5Q22.8 18.4 22 18.8L16.5 21.7Z")
            }
            // Upright in route actions. The location control rotates this by 42 degrees.
            "Navigation" -> {
                val arrow = if (outlined) "M12 1.3L19.8 19.2L12 16.1L4.2 19.2Z" else "M12 2L20.9 21L12 17.3L3.1 21Z"
                if (outlined) line(arrow, 2.15f) else {
                    fill(arrow)
                    line(arrow, 1.3f)
                }
            }
            // Compass-relative directions never mirror with the language of the UI.
            "TurnRight" -> line("M5 20V12Q5 8 9 8H20 M15.4 3.4L20 8L15.4 12.6", 3.05f)
            "TurnLeft" -> line("M19 20V12Q19 8 15 8H4 M8.6 3.4L4 8L8.6 12.6", 3.05f)
            "Straight" -> line("M12 20V4 M6 10L12 4L18 10", 3.05f)
            "TurnSlightRight" -> line("M6 20V15Q6 13.5 7.3 12.2L16 3.5 M8.8 3.5H16V10.7", 2.85f)
            "TurnSlightLeft" -> line("M18 20V15Q18 13.5 16.7 12.2L8 3.5 M15.2 3.5H8V10.7", 2.85f)
            "TurnSharpRight" -> line("M5 20V6Q5 2 8 5L19.5 16.5 M19.5 9.5V16.5H12.5", 2.8f)
            "TurnSharpLeft" -> line("M19 20V6Q19 2 16 5L4.5 16.5 M4.5 9.5V16.5H11.5", 2.8f)
            "UTurnLeft" -> line("M18.5 21V9.5C18.5 1.5 6 1.5 6 9.5V16 M2.4 12.4L6 16L9.6 12.4", 2.8f)
            "ZoomOutMap" -> line("M4 10V4H10 M14 4H20V10 M20 14V20H14 M10 20H4V14", 2.45f)
            "Search" -> {
                line(circle(10f, 10f, 7.15f), 2.45f)
                line("M15.3 15.3L21.1 21.1", 2.85f)
            }
            "Mic" -> {
                val capsule = "M9 5.1C9 1 15 1 15 5.1V11.1C15 15.2 9 15.2 9 11.1Z"
                if (outlined) line(capsule, 1.9f) else fill(capsule)
                line("M5.4 10.2V11.1C5.4 20 18.6 20 18.6 11.1V10.2 M12 18V22 M8.7 22H15.3", 1.95f)
            }
            "Settings" -> {
                line("M10.1 2.2H13.9L14.5 4.4L15.8 5L17.9 3.9L20.1 6.1L19 8.2L19.6 9.5L21.8 10.1V13.9L19.6 14.5L19 15.8L20.1 17.9L17.9 20.1L15.8 19L14.5 19.6L13.9 21.8H10.1L9.5 19.6L8.2 19L6.1 20.1L3.9 17.9L5 15.8L4.4 14.5L2.2 13.9V10.1L4.4 9.5L5 8.2L3.9 6.1L6.1 3.9L8.2 5L9.5 4.4Z", 1.9f)
                line(circle(12f, 12f, 3.6f))
            }
            "Bookmarks" -> {
                // A pair of overlapping cards with a ribbon on the front.
                line("M2 16V5Q2 2 5 2H16 M8 6H19Q22 6 22 9V19Q22 22 19 22H8Q5 22 5 19V9Q5 6 8 6Z", 1.9f)
                fill("M11 6H16V17L13.5 15.1L11 17Z")
            }
            "Bookmark", "BookmarkBorder" -> {
                val ribbon = "M5.5 5.5Q5.5 2.6 8.4 2.6H15.6Q18.5 2.6 18.5 5.5V21.2L12 16.6L5.5 21.2Z"
                if (outlined || name == "BookmarkBorder") line(ribbon) else fill(ribbon)
            }
            "Close", "Clear" -> line("M5.5 5.5L18.5 18.5 M18.5 5.5L5.5 18.5", 2.55f)
            "Add" -> line("M4 12H20 M12 4V20", 2.4f)
            "Remove" -> line("M4 12H20", 2.4f)
            "ChevronRight" -> line("M9 4.8L16 12L9 19.2", 2.7f)
            "ArrowBack" -> line("M15.5 3.7L7.2 12L15.5 20.3", 2.65f)
            "ArrowForward" -> line("M3.2 12H20.8 M13.3 4.5L20.8 12L13.3 19.5", 2.35f)
            "KeyboardArrowDown", "ExpandMore" -> line("M4.5 8.7L12 16.2L19.5 8.7", 2.5f)
            "KeyboardArrowUp", "ExpandLess" -> line("M4.5 15.3L12 7.8L19.5 15.3", 2.5f)
            "Check" -> line("M3.8 12.4L9.3 18L20.4 5.8", 2.75f)
            "CheckCircle" -> if (outlined) {
                line(circle(12f, 12f, 9.75f))
                line("M7 12.2L10.4 15.7L17.1 8.2", 2.2f)
            } else fill(circle(12f, 12f, 10.6f) + "M5.8 12.3L7.5 10.6L10.4 13.6L16.5 6.8L18.2 8.4L10.5 17.2Z")
            "RadioButtonUnchecked" -> line(circle(12f, 12f, 9.6f))
            "MoreHoriz", "MoreVert" -> fill(circle(4.9f, 12f, 1.95f) + circle(12f, 12f, 1.95f) + circle(19.1f, 12f, 1.95f))
            "List" -> {
                line("M9 5.5H21 M9 12H21 M9 18.5H21", 2.3f)
                fill(circle(3.8f, 5.5f, 1.55f) + circle(3.8f, 12f, 1.55f) + circle(3.8f, 18.5f, 1.55f))
            }
            "DragHandle" -> line("M4 8H20 M4 12H20 M4 16H20", 1.85f)
            "Share" -> line("M7.8 8.6H6Q3.7 8.6 3.7 11V19Q3.7 21.6 6.3 21.6H17.7Q20.3 21.6 20.3 19V11Q20.3 8.6 18 8.6H16.2 M12 14.7V1.8 M8 5.8L12 1.8L16 5.8")
            "Directions" -> {
                fill("M10.3 1.6Q12 0 13.7 1.6L22.4 10.3Q24 12 22.4 13.7L13.7 22.4Q12 24 10.3 22.4L1.6 13.7Q0 12 1.6 10.3Z " +
                    "M7 16.5V12.5Q7 9.7 9.8 9.7H13V6.7L18 10.9L13 15V12H10.4Q9.4 12 9.4 13V16.5Z")
            }
            "Place" -> {
                val pin = "M12 22C10.9 22 4.1 14.8 4.1 9.4C4.1 -0.7 19.9 -0.7 19.9 9.4C19.9 14.8 13.1 22 12 22Z"
                if (outlined) line(pin + circle(12f, 9.3f, 2.85f)) else fill(pin + circle(12f, 9.3f, 3.1f))
            }
            "MyLocation" -> {
                line(circle(12f, 12f, 7.7f) + "M12 1.4V4 M12 20V22.6 M1.4 12H4 M20 12H22.6")
                fill(circle(12f, 12f, 3.55f))
            }
            "History", "Schedule" -> {
                if (name == "History") line("M2.5 9A9.35 9.35 0 1 1 3.7 17 M2.4 3.9V9H7.5")
                else line(circle(12f, 12f, 9.55f))
                line("M12 6.4V12L15.9 14.8")
            }
            "Info" -> {
                line(circle(12f, 12f, 9.7f))
                fill(circle(12f, 7.1f, 1.35f))
                line("M10.5 11H12.1V17 M10.6 17H13.7", 1.95f)
            }
            "Language" -> line(circle(12f, 12f, 10f) + "M12 2C6.7 3.6 6.7 20.4 12 22C17.3 20.4 17.3 3.6 12 2Z M3 8.5H21 M3 15.5H21", 1.7f)
            "ContentCopy" -> line("M6.2 16.7H5Q2.5 16.7 2.5 14.2V4.9Q2.5 2.4 5 2.4H13.8Q16.3 2.4 16.3 4.9V6 M10 7.3H19Q21.5 7.3 21.5 9.8V19.1Q21.5 21.6 19 21.6H10Q7.5 21.6 7.5 19.1V9.8Q7.5 7.3 10 7.3Z")
            "Delete" -> line("M3.5 5.4H20.5 M9 5V4Q9 2.2 10.8 2.2H13.2Q15 2.2 15 4V5 M5.3 6L6.3 19Q6.5 21.7 9 21.7H15Q17.5 21.7 17.7 19L18.7 6 M10 9.4L10.3 17.6 M14 9.4L13.7 17.6", 1.85f)
            else -> if (!category(name) && !action(name, outlined) && !utility(name, outlined)) return null
        }
    }
    return builder.build()
}

// Compact silhouettes and generous counters keep the category artwork legible at chip size.
private fun ImageVector.Builder.category(name: String): Boolean {
    when (name) {
        "Restaurant" -> {
            line("M3 2.5V8Q3 11 6.5 11Q10 11 10 8V2.5 M6.5 2.5V10", 1.85f)
            line("M6.5 10.7V21 M18.7 3V21", 2.65f)
            fill("M18.8 1.7C15 2.1 13.5 6.8 13.5 11.7Q13.5 13.3 15.1 13.3H19.7V2.7Q19.7 1.7 18.8 1.7Z")
        }
        "LocalCafe" -> {
            fill("M2 6Q2 4.4 3.6 4.4H16.5Q18 4.4 18 6V11.6Q18 17.4 12.2 17.4H7.8Q2 17.4 2 11.6Z")
            line("M16.5 6.5H18.8C23.1 6.5 23.1 13.7 18.4 13.7H16.7 M2.6 20.4H18.2", 2.15f)
        }
        "LocalGasStation", "EvStation" -> {
            val unit = "M3.4 21V5.1Q3.4 2.3 6.2 2.3H12.1Q14.9 2.3 14.9 5.1V21Z"
            val window = "M5.6 5.6Q5.6 4.6 6.6 4.6H11.7Q12.7 4.6 12.7 5.6V9Q12.7 10 11.7 10H6.6Q5.6 10 5.6 9Z"
            val bolt = "M10.8 4L5.2 12.4H8.5L7.3 18.8L13 10.2H9.7Z"
            fill(unit + if (name == "EvStation") bolt else window)
            line("M2.5 21H16 M14.4 12H15.8Q17.7 12 17.7 14V17C17.7 20 21.2 20 21.2 17V7.3L17.8 3.9", 1.9f)
            if (name == "LocalGasStation") fill("M18.3 5.8L21.2 8.5V11Q18.3 11 18.3 8Z")
        }
        "LocalGroceryStore", "ShoppingCart" -> {
            line("M1.8 3.2H4L6.6 15Q6.9 16.5 8.6 16.5H19.3", 2.2f)
            fill("M5.2 6H20.8Q22.6 6 22 7.8L20.3 13.2Q20 14 18.7 14H6.6Z" +
                circle(8.5f, 20.5f, 1.75f) + circle(18.1f, 20.5f, 1.75f))
        }
        "LocalParking" -> fill("M5.5 21V3Q5.5 2 6.5 2H13C22.5 2 22.5 15.6 13 15.6H10V21Q10 22 9 22H6.5Q5.5 22 5.5 21Z M10 5.8V11.9H12.6C16.7 11.9 16.7 5.8 12.6 5.8Z")
        "LocalPharmacy" -> {
            line("M3.9 12.7L12.7 3.9C17.7 -1.1 25.1 6.3 20.1 11.3L11.3 20.1C6.3 25.1 -1.1 17.7 3.9 12.7Z")
            fill("M8 8L12.7 3.9C17.7 -1.1 25.1 6.3 20.1 11.3L16 16Z")
        }
        "LocalHospital" -> {
            val cross = "M9 2.5H15V9H21.5V15H15V21.5H9V15H2.5V9H9Z"
            fill(cross)
            line(cross, 1.1f)
        }
        "Hotel" -> {
            line("M2.3 5V20 M2.3 15.5H21.7V20", 2.55f)
            fill(circle(6.8f, 10.1f, 3f) + "M11 14.5V7.8Q11 6.6 12.3 6.6H18Q22.9 6.6 22.9 11.5V15.5Z")
        }
        "LocalPostOffice" -> {
            fill("M3 4.3H21L12 12Z M1.5 5.6L10.5 13.5Q12 14.8 13.5 13.5L22.5 5.6V16.8Q22.5 20 19.3 20H4.7Q1.5 20 1.5 16.8Z")
        }
        "LocalBar" -> {
            line("M2.7 3.4H21.3L12 14.2Z M12 14V21 M7.4 21H16.6", 2.15f)
            fill("M6 7H18L12 14Z")
        }
        "Park" -> {
            fill("M12 1L19.2 10H16.7L21 15H17.8L21.5 19H13.6V22.7H10.4V19H2.5L6.2 15H3L7.3 10H4.8Z")
        }
        "Cabin" -> {
            line("M4.7 18.5L14 2.4 M19.3 18.5L10 2.4 M2 20.5H22", 2.5f)
            fill("M12 5.8L20.5 20H16L12 13L8 20H3.5Z")
        }
        "AccountBalance" -> {
            fill("M1.4 7L12 1.6L22.6 7V8H1.4Z")
            line("M5 10.8V17.4 M12 10.8V17.4 M19 10.8V17.4", 3f)
            line("M2.5 21.5H21.5", 2.5f)
        }
        "LocalAtm" -> {
            line("M18.1 6.4C16.5 1.9 5.8 2.7 5.8 7.9C5.8 13.8 18.5 10.1 18.5 16.2C18.5 21.4 7.6 22.1 5.6 17.4 M12 1.4V22.6", 2.3f)
        }
        "Attractions" -> {
            line(circle(12f, 10.5f, 8f) + "M5.5 21.6L12 10.5L18.5 21.6 M12 10V3 M5 6.5L18.6 14 M5.4 14L19 6.5", 1.7f)
            fill(circle(12f, 10.5f, 2.3f) + circle(12f, 2.5f, 1.9f) + circle(5f, 6.5f, 1.9f) +
                circle(19f, 6.5f, 1.9f) + circle(5f, 14.5f, 1.9f) + circle(19f, 14.5f, 1.9f))
        }
        else -> return false
    }
    return true
}

private fun ImageVector.Builder.action(name: String, outlined: Boolean): Boolean {
    when (name) {
        "DirectionsCar" -> {
            val body = "M2.4 14Q2.4 11.9 4.4 10L6 5.6Q6.6 3.8 9.2 3.8H14.8Q17.4 3.8 18 5.6L19.6 10Q21.6 11.9 21.6 14V18.7Q21.6 20.6 19.7 20.6H19Q17.1 20.6 17.1 18.7V17.8H6.9V18.7Q6.9 20.6 5 20.6H4.3Q2.4 20.6 2.4 18.7Z"
            val glass = "M6.4 10L7.6 6.7Q7.9 5.7 9 5.7H15Q16.1 5.7 16.4 6.7L17.6 10Z"
            val lights = circle(6.1f, 14f, 1.35f) + circle(17.9f, 14f, 1.35f)
            if (outlined) {
                line(body + " M4.5 10H19.5", 1.8f)
                fill(lights)
            } else fill(body + glass + lights)
            line("M4.3 10L2.1 9.2 M19.7 10L21.9 9.2")
        }
        "DirectionsBike" -> {
            line(circle(5f, 15.8f, 3.7f) + circle(19f, 15.8f, 3.7f), 1.8f)
            line("M11.9 17.1V13L8.9 10.5L12.7 6.8L15.7 10H19.2", 2.45f)
            fill(circle(15.5f, 3.8f, 2.15f))
        }
        "DirectionsWalk" -> {
            fill(circle(14.1f, 3.5f, 2.35f))
            line("M5.4 12.4L6.8 8.9L11.6 7.3L15.5 11.5L18.8 12.4", 2.15f)
            line("M11.6 7.9L10.5 13.4L14.6 16.9L15.7 21.6 M10.5 13.4L9.4 17.6L5.4 21.5", 2.65f)
        }
        "DirectionsBus" -> {
            fill("M3.6 6Q3.6 2 8 2H16Q20.4 2 20.4 6V19.7Q20.4 22 18.6 22Q16.7 22 16.7 19.8H7.3Q7.3 22 5.4 22Q3.6 22 3.6 19.7Z " +
                "M5.7 6.8H18.3V13H5.7Z M9 3.8H15V5.2H9Z" + circle(7f, 16.4f, 1.35f) + circle(17f, 16.4f, 1.35f))
            line("M2 8V12 M22 8V12")
        }
        "DirectionsSubway" -> {
            line("M2 20V11C2 -1 22 -1 22 11V20 M8 17.5L6 21 M16 17.5L18 21", 1.9f)
            fill("M5.2 11C5.2 3 18.8 3 18.8 11V15Q18.8 18 16 18H8Q5.2 18 5.2 15Z " +
                "M7.4 11C7.4 5.5 16.6 5.5 16.6 11Z" + circle(8.5f, 14.5f, 1.2f) + circle(15.5f, 14.5f, 1.2f))
        }
        "DirectionsTransit", "Train" -> {
            fill("M4 6Q4 1.5 9 1.5H15Q20 1.5 20 6V13.7Q20 18 15.8 18H8.2Q4 18 4 13.7Z " +
                "M6.3 6Q6.3 4.6 7.7 4.6H16.3Q17.7 4.6 17.7 6V10.5H6.3Z" + circle(7.8f, 14.3f, 1.3f) + circle(16.2f, 14.3f, 1.3f))
            if (name == "Train") line("M12 4V11", 1.75f)
            line("M8.8 17.3L5 21.8 M15.2 17.3L19 21.8 M7.2 20.4H16.8", 1.9f)
        }
        "Home" -> {
            line("M1.9 11.3L11 3.3Q12 2.4 13 3.3L22.1 11.3", 2.4f)
            fill("M4.3 11.1L12 4.4L19.7 11.1V19Q19.7 21.3 17.4 21.3H14.4V15Q14.4 14 13.4 14H10.6Q9.6 14 9.6 15V21.3H6.6Q4.3 21.3 4.3 19Z")
        }
        "Work" -> {
            line("M8 6V4.4Q8 2.8 9.6 2.8H14.4Q16 2.8 16 4.4V6")
            fill("M2 12V9Q2 6 5 6H19Q22 6 22 9V12H13V11H11V12Z M2 13.6H11V15H13V13.6H22V18Q22 21 19 21H5Q2 21 2 18Z")
        }
        "Person" -> fill(circle(12f, 6.9f, 4.9f) + "M2.9 20.1C2.9 11 21.1 11 21.1 20.1Q21.1 22 19 22H5Q2.9 22 2.9 20.1Z")
        "Favorite" -> {
            val heart = "M12 21C10.3 20 2 14.3 2 8.5C2 2.6 8.5 1 12 6C15.5 1 22 2.6 22 8.5C22 14.3 13.7 20 12 21Z"
            if (outlined) line(heart) else fill(heart)
        }
        "Star", "StarBorder", "StarHalf" -> {
            val star = "M12 2L14.9 8.6L22 9.3L16.7 14.1L18.2 21.1L12 17.5L5.8 21.1L7.3 14.1L2 9.3L9.1 8.6Z"
            line(star, 1.85f)
            if (!outlined && name == "Star") fill(star)
            if (name == "StarHalf") fill("M12 2V17.5L5.8 21.1L7.3 14.1L2 9.3L9.1 8.6Z")
        }
        else -> return false
    }
    return true
}

private fun ImageVector.Builder.utility(name: String, outlined: Boolean): Boolean {
    when (name) {
        "Call" -> fill("M2 5.3Q2 3.9 3.5 2.9L5 2Q6.8 1 7.8 2.7L10.2 6.5Q11 7.9 9.8 9L8.2 10.5Q10 14.1 13.7 15.8L15.2 14.2Q16.4 13 17.8 13.9L21.5 16.2Q23 17.2 22 19L21.1 20.5Q20.2 22 18.5 22C11.4 21.9 2 12.3 2 5.3Z")
        "Streetview" -> {
            fill(circle(12f, 4.8f, 3f) + "M6.8 13.4C6.8 7.5 17.2 7.5 17.2 13.4V14.5H6.8Z")
            line("M4.6 12.8C-1.8 16 4.1 20 12.5 19.5 M19.5 12.8C23.1 14.6 22.6 16.9 19.5 18 M10.7 17L14 19.5L10.7 22")
        }
        "PhotoLibrary" -> {
            line("M6.2 5.6Q6.2 2.4 9.4 2.4H18.8Q22 2.4 22 5.6V14Q22 17.2 18.8 17.2H9.4Q6.2 17.2 6.2 14Z M2 6V17.6Q2 21.4 5.8 21.4H18")
            fill("M6.7 14.6L10 11.4L12.2 13.2L16.8 8.4L21.4 13V16.8H7.5Z" + circle(10.5f, 7f, 1.65f))
        }
        "Edit" -> line("M3 21L4.1 15.9L17.3 2.7Q18.6 1.4 19.9 2.7L21.3 4.1Q22.6 5.4 21.3 6.7L8.1 19.9Z M15.7 4.5L19.5 8.3 M4.5 15.7L8.3 19.5", 1.85f)
        "Refresh" -> line("M19.7 6.6A9.2 9.2 0 1 0 20.5 15.8 M20 1.8V7.3H14.5", 2.3f)
        "Undo" -> line("M9 3L3 9L9 15 M3.5 9H15C23 9 23 21 15 21H10", 2.25f)
        "OpenInNew" -> line("M10.6 5H6Q3 5 3 8V18Q3 21 6 21H16Q19 21 19 18V13.4 M11 13L21.2 2.8 M14.2 2.8H21.2V9.8")
        "SwapVert" -> line("M2.8 7.5L7.5 2.8L12.2 7.5 M7.5 3V20 M11.8 16.5L16.5 21.2L21.2 16.5 M16.5 21V4", 2.15f)
        "Shield" -> line("M12 2L20 5V11C20 16.7 16.8 20 12 22C7.2 20 4 16.7 4 11V5Z M8.3 11.8L10.8 14.4L15.9 9")
        "Palette" -> {
            line("M12 2.5C-0.1 2.5 -1.4 19.2 10.1 21.4C16.9 22.7 9.4 15.2 16.7 15.2C25.1 15.2 22.2 2.5 12 2.5Z")
            fill(circle(6.6f, 12.8f, 1.6f) + circle(8.2f, 8f, 1.6f) + circle(12.8f, 6.6f, 1.6f) + circle(17.1f, 9.6f, 1.6f))
        }
        "CloudDownload" -> line("M6.2 17.9C0.6 17.9 -0.1 10.3 5.3 9.3C6.1 1.9 16.1 1.1 18 8.2C24.8 8.9 24 17.9 17.8 17.9 M12 10V21 M8.2 17.4L12 21.2L15.8 17.4", 1.95f)
        "Speed" -> {
            line(circle(12f, 12f, 9.8f) + "M5.9 12H6.8 M7.6 7.6L8.3 8.3 M12 5.8V6.8 M17.2 12H18.1 M11.7 12.3L16.5 7.5", 1.9f)
            fill(circle(11.6f, 12.4f, 2.1f))
        }
        "Storefront" -> line("M2 9L4.2 3H19.8L22 9C22 12.7 17.2 12.7 17.2 9C17.2 12.7 12 12.7 12 9C12 12.7 6.8 12.7 6.8 9C6.8 12.7 2 12.7 2 9Z M4 12V21H20V12 M10 21V15H14V21", 1.9f)
        "VolumeUp", "VolumeOff" -> {
            val speaker = "M2 9H5.5L11.4 4V20L5.5 15H2Z"
            if (outlined) line(speaker) else fill(speaker)
            if (name == "VolumeOff") line("M15.4 8.8L21.8 15.2 M21.8 8.8L15.4 15.2", 2.25f)
            else line("M15.7 8C17.6 10.1 17.6 13.9 15.7 16 M18.9 4.8C22.7 8.8 22.7 15.2 18.9 19.2")
        }
        "PlayArrow" -> fill("M5.5 4Q5.5 1.6 7.6 2.8L21 10.7Q23 12 21 13.3L7.6 21.2Q5.5 22.4 5.5 20Z")
        "Pause" -> line("M7.5 5V19 M16.5 5V19", 5f)
        "Warning" -> {
            val triangle = "M10.4 3.8Q12 1.1 13.6 3.8L21.7 18Q23.1 20.6 20.2 20.6H3.8Q0.9 20.6 2.3 18Z"
            if (outlined) {
                line(triangle + " M12 8.3V13.2")
                fill(circle(12f, 16.6f, 1.2f))
            } else fill(triangle + "M10.8 8H13.2L13 13.7H11Z" + circle(12f, 16.8f, 1.25f))
        }
        "Layers" -> {
            fill("M1 7L12 1.5L23 7L12 12.5Z")
            line("M2 12L12 17L22 12 M2 16.7L12 21.7L22 16.7", 2.2f)
        }
        else -> return false
    }
    return true
}
