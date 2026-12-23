# Orestro Maps tuning reference

This table comes from [Vela v0.5.3476](https://github.com/PimpinPumpkin/Vela/blob/v0.5.3476/SPEC.md). The core tests compare it with the tuning defaults in the source.

### 11.5 Tuning dials

`Calibration.tune(key, compiledDefault)` reads a dial: the phone's adb override first, then the
bundle's `tuning`, then the compiled default. A value that is not a finite number is skipped.
The override is `adb shell setprop debug.vela.tune.<key> <n>`. `AppTune.install` hands its
reader to `:core` as `TuneOverride.reader` before `VelaApp` injects anything, so a dial read in
`:core` (`RecheckDials`, the nearby-places fan-out) takes the override too. App code reads
through `AppTune.value` and `AppTune.on`, which are the same read. Each key's property is read
at most once a second, so a setprop applies within a second and a dial read every frame costs a
map lookup.

An `adb-only` key is read with `AppTune.local`, `localOn` or `text`, never from the bundle. A
switch that opens the app up for inspection is one of these.

A pushed value reaches a phone at its next launch and only a newer push undoes it, so a remote
dial that sizes or times something is clamped where it is read. A Clamp of `none` is an
adb-only number or a threshold where any value is safe. A switch is on at 0.5 and above unless
its row says otherwise.

`TuningDialsTest` scans the `:core` and `:app` sources and fails when a key read there has no
row, a row names a key nothing reads, a row's Reach does not match how the key is read, or the
rows are out of order. One row per key on one line, sorted by key with case ignored.

| Key | Default | Clamp | Reach | Read in | What it does |
| --- | --- | --- | --- | --- | --- |
| `againstPassFixes` | 2 (`NavEngine.AGAINST_PASS_FIXES`) | 1 to 2: with 3 the car collects the reroute's hits first | remote+adb | `NavEngine.kt` | fixes in a row a match that rule moves more than 80 m ahead must hold for before progress takes it |
| `againstPassM` | 20 (`NavEngine.AGAINST_PASS_M`) | 0 turns it off, else up to 100 | remote+adb | `NavEngine.kt` | on a drive at 5 m/s or more, meters added to a match on a pass of the line running more than 120 degrees against the car's course, so on a route that drives a road twice the car is placed on the pass going its way (4.6, Progress and off route) |
| `againstPassSkip` | 1 | switch | remote+adb | `NavEngine.kt` | when progress lands on the pass back by the against-pass rule's jump, the steps it went past are skipped with nothing said and guidance goes on with the step ahead (4.6, Progress and off route); 0 leaves the steps within 75 m behind the landing point to be said |
| `agedSession` | 1 | switch | remote+adb | `GoogleMapsDataSource.kt` | per-place requests (details, photos, the review feed) ride the WebView's aged Google session; 0 sends them on the app's own |
| `alongWindows` | 10 (`RouteCorridor.MAX_WINDOWS`) | 1 to 10 | remote+adb | `MapViewModel.kt` | search windows along a long route (5.6) |
| `ambientBothSettleMs` | 1500 | 300 to 5000 | remote+adb | `MapAskDials.kt` | the same wait in Both mode |
| `ambientCapMax` | 140 | 20 to 300, not under `ambientCapMin` | remote+adb | `MapViewModel.kt` | nearby places on screen from z17.5 in (5.4) |
| `ambientCapMin` | 45 | 10 to 200 | remote+adb | `MapViewModel.kt` | nearby places on screen at z14 and out; the cap ramps to `ambientCapMax` by z17.5 |
| `ambientFanoutPermits` | 4 | 1 to 13 | remote+adb | `GoogleMapsDataSource.kt` | parses at a time in the nearby-places fan-out; read once per process |
| `ambientFreshSec` | 180 | 0 to 1800 | remote+adb | `MapAskDials.kt` | a fetch this recent that covers the view is reused with no new ask (disk-loaded areas never count) |
| `ambientHoldHidden` | 1 | switch | remote+adb | `MapAskDials.kt` | no nearby-places fan-out while nothing of the map can be seen: one under way stops, the Both-mode twin pass waits, and the view is asked for when the map shows (5.4) |
| `ambientMinZoom` | 14 | 13 to 17 | remote+adb | `MapAskDials.kt` | below this zoom no fan-out runs and Google's dots clear |
| `ambientMoveM` | 180 | 50 to 2000 | remote+adb | `MapAskDials.kt` | a pan this far asks for the view's places again |
| `ambientPrefetch` | 1 | switch | remote+adb | `MapAskDials.kt` | the four-neighbor fan-out warm-up (Google mode, unmetered only) |
| `ambientSettleMs` | 300 | 100 to 3000 | remote+adb | `MapAskDials.kt` | wait after the view settles before the fan-out |
| `ambientSlimRefetch` | 1 | switch | remote+adb | `FanoutDials.kt` | the one refetch of a cold session's stripped pool |
| `ambientTerms` | 15 | 1 to 15 | remote+adb | `FanoutDials.kt` | cap on the nearby-places fan-out's category searches; keeps places, school, park first (cap 8 = the lean set) |
| `ambientZoomDelta` | 0.8 | 0.3 to 3 | remote+adb | `MapAskDials.kt` | a zoom change this large asks again |
| `arriveAheadDeg` | 35 (`NavEngine.ARRIVE_AHEAD_DEG`) | 0 turns it off, else up to 80 | remote+adb | `NavEngine.kt` | a destination within this many degrees of straight on past the end of the route's line, its direction over the last 8 m, has no side: "You will arrive at your destination", "You have arrived" (4.6, Guidance) |
| `arriveAheadRouterDeg` | 20 (`NavEngine.ARRIVE_AHEAD_ROUTER_DEG`) | 0 keeps every such side, else up to `arriveAheadDeg` | remote+adb | `NavEngine.kt` | the same for a side the router read against its own line (an OSRM, Valhalla or on-phone route): taken away only this near straight on |
| `arriveDetourM` | 5 (`NavEngine.ARRIVE_DETOUR_M`) | 0 to 40 | remote+adb | `NavEngine.kt` | the straight-line arrivals (40 m moving, 60 m stopped) count on the line only when the line left to the arrival is at most this longer than the straight line to it: no arriving before a last corner, such as the turn into a lot (4.6, Guidance) |
| `arriveNearM` | 25 (`NavEngine.ARRIVE_NEAR_M`) | 0 to 40 | remote+adb | `NavEngine.kt` | within this of the arrival in a straight line the straight-line arrivals count whatever the line does |
| `arriveOffLineM` | 20 (`NavEngine.ARRIVE_OFF_LINE_M`) | 5 to 60 | remote+adb | `NavEngine.kt` | a car this far or more off the line has left it, and the straight-line arrivals count as before |
| `arriveOnLine` | 1 | switch | remote+adb | `NavEngine.kt` | the straight-line arrivals wait for a car on a line that still turns before its end (`arriveDetourM`, `arriveNearM`, `arriveOffLineM`); 0 off |
| `bikeShareGroupsMin` | 10 | 5 to 120 | remote+adb | `OpenServiceDials.kt` | how long the bike-share systems found around the view or a trip are kept |
| `bikeShareRefreshSec` | 60 | 30 to 600 | remote+adb | `OpenServiceDials.kt` | how often the bike-share stations around the view are asked again |
| `browseZoom` | 15.5 | 12 to 18 | remote+adb | `VelaMapView.kt` | zoom of the launch fly-to, of Re-center with nothing open, and of a fly to a place with its sheet up |
| `browseZoomFocus` | 16.5 | 12 to 18 | remote+adb | `VelaMapView.kt` | zoom of Re-center with a sheet or side panel up |
| `browseZoomWide` | 14.5 | 12 to 18 | remote+adb | `VelaMapView.kt` | zoom of a fly to a target with no sheet up |
| `camLeadS` | 0.4 | 0 to 2 | remote+adb | `VelaMapView.kt` | seconds ahead of the arrow the drive camera aims; 0 aims at the arrow. Read every 2 s |
| `camTurnTau` | 0.35 | 0.1 to 3, else the default | adb-only | `VelaMapView.kt` | seconds the drive camera takes to swing through a turn; read once per drive |
| `carCachedStreets` | 1 | switch | remote+adb | `CarMapRenderer.kt` | offline away from the downloaded regions at street zoom, the car map keeps its streamed source for MapLibre's tile cache, as the phone does under `offlineCachedStreets`, which must be on too (7.2, Basemap, offline; 7.5 rule 7); 0 draws the world file there at every zoom |
| `carCheck` | unset | 1 to 5, else none | adb-only | `CarReadiness.kt` | stands in a phone state for the Android Auto readiness check: 1 not recorded, 2 ready, 3 sandboxed Play, 4 no Play, 5 no Android Auto (10.6) |
| `carDriveAlerts` | 1 | switch | remote+adb | `DriveAlerts.kt` | a drive on the car screen with no phone navigation controller gets the speeding and camera alerts along its route from the car's fixes (4.7, Alerts from the fixes); 0 leaves it with none |
| `carFrameCap` | 0 | 0, or 15 to 60 | remote+adb | `CarLiveMap.kt` | the live car map's frame cap, frames a second (10.6, The map); 0 takes the car display's rate (30 to 60), and a cap below it holds the map there, for a host that sends the car fewer frames than its display reports. Read at each new car surface |
| `carGlanceMin` | 0.6 | 0 to 1.5 | remote+adb | `CarMapRenderer.kt` | the least overlay scale for the car map's arrow and speed badge and limit sign (`CarScale.glance`, 10.6): they are drawn as on a surface of at least this over 0.6 times 160 dpi, never taking more of the screen than of an 800 by 480 screen at 160 dpi; 0.6 changes nothing at 160 dpi and above, and 0 turns the floor off |
| `carLiveMap` | 1 | switch | remote+adb | `CarMapRenderer.kt` | the car screen's map is the live `MapView` (10.6); 0 draws it with snapshots. Read at each new car surface |
| `carNoRouteAlerts` | 1 | switch | remote+adb | `DriveAlerts.kt` | the speeding and camera alerts run from the fixes with a car screen up and no route, as in driving mode (4.7, Alerts from the fixes); 0 runs them in driving mode only |
| `carQueryIntents` | 1 | switch | remote+adb | `SearchCarScreen.kt` | car search reads "navigate to X", "take me home" and filler words as the phone's search does (9.5, 10.6); 0 searches the text as said |
| `carReadiness` | 0 | switch | adb-only | `CarReadiness.kt` | turns on the Android Auto readiness page and card, built and not shipped (10.6); read once per process |
| `carVoiceHandoff` | 1 | switch | remote+adb | `CarVoiceHandoff.kt` | the spoken lines and chimes go to a car app that takes them (Gearslip's map voice service) for the car's directions channel, and that app's own spoken turns stay quiet (10.6, Voice through the car app); 0 leaves the car app to speak the turns |
| `cjkSpeechCps` | 5 (`CJK_SPEECH_CPS`) | 2 to 20 | remote+adb | `NavStrings.kt` | characters a second a Chinese or Japanese line is taken to be said at, for the engine's "over before the turn" tests (4.6, Guidance); 13 measures it as an alphabet |
| `cookieLog` | 0 | switch | adb-only | `CronetTransport.kt` | logs (`VelaCookies`) each Google request's Cookie header by count and bytes, each cookie's name and value length, the reply's status and the cookies it set; never a value (3.6, Sessions) |
| `crawlFraction` | 0.35 (`CRAWL_FRACTION`) | 0.1 to 0.8 | remote+adb | `RecheckDials.kt` | under this share of the step's own pace is a crawl (4.6) |
| `crawlMinPaceMps` | 12 (`CRAWL_MIN_PACE_MPS`) | 5 to 30 | remote+adb | `RecheckDials.kt` | a step timed slower than this, in m/s, never counts as a crawl |
| `crawlRecheckSec` | 45 (`CRAWL_RECHECK_INTERVAL_MS`) | 20 to 120, not over `recheckSec` | remote+adb | `RecheckDials.kt` | re-check interval while the car crawls |
| `crawlResetSec` | 120 (`CRAWL_RESET_MS`) | 30 to 600 | remote+adb | `RecheckDials.kt` | a crawl this long over starts the count again |
| `crawlTries` | 4 (`CRAWL_FAST_TRIES`) | 0 to 10 | remote+adb | `RecheckDials.kt` | early re-checks per crawl; 0 turns the crawl watch off |
| `deadLinkPhoneFirst` | 1 | switch | remote+adb | `GoogleMapsDataSource.kt` | planning a route while Vela's requests are failing with nothing answered since (`NetHealth.linkDown`, 7.4) takes the reroute's phone-first path where a downloaded region covers the trip (4.1); 0 waits out the open router's tries |
| `deadLinkSearchMs` | 2500 (`DEAD_LINK_SEARCH_MS`) | 1000 to 12000, 0 off | remote+adb | `MapViewModel.kt` | how long of a search's wait for Google Vela's requests must be failing before it answers from the downloaded places (7.4); 0 waits out the call timeout |
| `degradedRecheckSec` | 20 | 10 to 120, never over recheckSec | remote+adb | `RecheckDials.kt` | re-check interval while the route is degraded or off Google's line (the fast heal) |
| `degradedTries` | 6 | 0 to 10, 0 turns the fast heal off | remote+adb | `RecheckDials.kt` | fast-heal re-checks per degraded route, then the normal interval |
| `demoClock` | unset | above 0, else none | adb-only | `DemoClock.kt` | pins "now" to this many minutes after midnight, for screenshots |
| `demoSpeedup` | 1 | above 1, else 1 | adb-only | `MapScreen.kt`, `NavController.kt` | runs Simulate driving this many times faster |
| `departureTwins` | 1 | switch | remote+adb | `OpenServiceDials.kt` | a run two transit feeds list is one row on a station's board (8, Stops and boards); 0 lists each feed's copy |
| `detailsCacheSec` | 900 | 60 to 86400 | remote+adb | `MapAskDials.kt` | how long a place's details (popular times) are reused |
| `devCommands` | 0 | switch | adb-only | `DevCommands.kt` | lets the adb developer commands answer and act (14.2, Developer commands) |
| `directionsRerouteTries` | 1 | 1 to 3 | remote+adb | `DirectionsDials.kt` | Google directions tries on a reroute (urgent fetch) |
| `directionsRetryMs` | 300 | 200 to 5000 | remote+adb | `DirectionsDials.kt` | backoff step: the wait before retry n is this times n, jittered by half |
| `directionsTries` | 3 | 1 to 3 | remote+adb | `DirectionsDials.kt` | Google directions tries on a planning fetch |
| `divergeBack` | 1 | switch | remote+adb | `DirectionsDials.kt` | the open route also leaves Google's course where its own line runs `divergeBackM` from Google's (4.2, The via-snap); 0 reads only Google's line |
| `divergeBackM` | 500 | 100 to 5000 | remote+adb | `DirectionsDials.kt` | meters a point of the open route may be from Google's line before the two go different ways |
| `divergeBackStepM` | 100 | 25 to 1000 | remote+adb | `DirectionsDials.kt` | the open route is read every this many meters for `divergeBack` |
| `divergeEdgeM` | 15 | 2 to 50 | remote+adb | `RouteGeometry.kt` | meters from a junction of the open route to the start of the matcher's road piece that tells whether it is on a freeway (4.6, `freewayDiverges`) |
| `divergeEdges` | 1 | switch | remote+adb | `RouteGeometry.kt` | the matcher's road class marks the open route's freeway junctions where the open router gives no class, for the lane advice (4.6); 0 reads only the open router's classes, which the FOSSGIS server does not send |
| `dotLog` | 0 | switch | adb-only | `MapViewModel.kt`, `VelaMapView.kt`, `CarMapRenderer.kt` | logs each fix's distance to the dot, the road snap's timings and the road heading against the course (`VelaDot`) |
| `driveCameraMaxS` | 600 | 0 to 3600 | remote+adb | `DriveOptions.kt` | the most seconds a Drive options camera replan's pick may add over the fastest answer (4.4, Drive options) |
| `driveCameraRank` | 1 | switch | remote+adb | `DriveOptions.kt` | a Drive options replan with Avoid cameras on leads with the answer past the fewest mapped cameras (4.4, Drive options); 0 keeps the router's order |
| `driveCameraShare` | 0.25 | 0 to 1 | remote+adb | `DriveOptions.kt` | the most a Drive options camera replan's pick may add, as a share of the fastest answer's time; the lesser of this and `driveCameraMaxS` counts |
| `drivenOfferAlways` | 0 | switch | adb-only | `NavController.kt` | offers to save the route driven after every drive, whether or not it left the planned one |
| `exitEarly` | 1 | switch | remote+adb | `VoiceDials.kt` | a drive's two-mile line before a freeway exit at the end of a long stretch (4.6, Guidance); 0 turns it off |
| `exitEarlyM` | 3200 (`EXIT_EARLY_M`) | 1600 to 5000 | remote+adb | `VoiceDials.kt` | meters before the exit the two-mile line is said |
| `exitEarlyMps` | 22.2 (`EXIT_EARLY_MPS`) | 0 to 40 | remote+adb | `VoiceDials.kt` | the slowest the car may be going, in m/s, for the two-mile line |
| `exitEarlyStretchM` | 4800 (`EXIT_EARLY_STRETCH_M`) | `exitEarlyM` to 20000 | remote+adb | `VoiceDials.kt` | the shortest stretch from the merge, ramp, fork or keep before an exit (or the route's start) that has the two-mile line |
| `exitFarM` | 850 (`EXIT_FAR_M`) | 400 to 1250, 0 turns it off | remote+adb | `VoiceDials.kt` | the farthest out a drive's freeway exit says its first approach line, "In half a mile" |
| `farNearGapS` | 12 (`NavEngine.FAR_NEAR_GAP_S`) | 0 turns it off, else 1 to 30 | remote+adb | `VoiceDials.kt` | on a drive, a roundabout's or U-turn's far line due less than this many seconds before its near line, at 15 m/s or the car's speed when faster, is not said, and the near line is the step's one approach line (4.6, Guidance) |
| `fasterOfferTtlS` | 45 (`FASTER_OFFER_TTL_S`) | 0, or 15 to 600 | remote+adb | `NavSession.kt` | an unanswered faster-route offer is dropped as a dismissal after this many seconds, so re-checks go on (4.6, Rechecks and faster routes); 0 never drops it |
| `fasterTurnOff` | 1 | switch | remote+adb | `NavSession.kt` | a faster route is offered only with its turn off the road being driven far enough ahead, and an offer up goes when the car reaches that turn (4.6, Rechecks and faster routes); 0 offers and takes it wherever the turn is |
| `fasterTurnOffDropS` | 4 (`FASTER_TURN_OFF_DROP_S`) | 0 to 30 | remote+adb | `NavSession.kt` | an offer up is withdrawn once its turn off this road is this many seconds ahead at the car's speed (at least 40 m) |
| `fasterTurnOffLeadS` | 12 (`FASTER_TURN_OFF_LEAD_S`) | 0 to 60 | remote+adb | `NavSession.kt` | a faster route is offered only when its turn off this road is at least this many seconds ahead at the car's speed, or `fasterTurnOffMinM` |
| `fasterTurnOffMinM` | 150 (`FASTER_TURN_OFF_MIN_M`) | 0 to 2000 | remote+adb | `NavSession.kt` | the least meters ahead that turn must be when offered |
| `feedDump` | 0 | switch | adb-only | `VelaApp.kt` | saves raw review-feed replies to the app's files; read at launch |
| `fitFlipDeg` | 60 (`StepFit.FLIP_DEG`) | 0 (off), else 30 to 179 | remote+adb | `StepFit.kt` | a bare turn with no bend its way, on a bend the other way this sharp within 20 m, takes the line's side instead of being dropped (4.2, Steps on the line); 0 turns it off |
| `fixLead` | 1 | switch | remote+adb | `VelaMapView.kt` | carries each fix forward by its age along its course (`FixAge`); 0 takes it as it is |
| `freeFusedOff` | 0 | switch | remote+adb | `FreeFused.kt` | 1 steers guidance by the fix as it came instead of FreeFused (4.6) |
| `gestureDeclutter` | 0 | switch, not 0 | adb-only | `VelaMapView.kt` | brings back hiding the drive's labels during gestures, for A/B |
| `googleArriveSide` | 1 | switch | remote+adb | `NavEngine.kt` | a route from Google's answer says the destination's side as Google's reply gives it, or none where it gives none (4.6, Guidance); 0 reads the pin as for the other routers |
| `googleKeepFill` | 1 | switch | remote+adb | `NamingDials.kt` | such a keep that the built hybrid route still has no step for goes in as a keep step at Google's point, with the open router's lanes at that junction (4.2, Stretches); 0 sends the route out as it was stitched |
| `googleKeepFillAheadM` | 150 (`GoogleKeepFill.AHEAD_M`) | 0 to 400 | remote+adb | `NamingDials.kt` | meters past Google's point that a name change is the keep's road, and a straight-on step is moved back to the point to become the keep |
| `googleKeepFillLaneM` | 200 (`GoogleKeepFill.LANE_M`) | 30 to 400 | remote+adb | `NamingDials.kt` | meters along the line from Google's point that the open router's junction may be for its lanes to be the keep's |
| `googleKeepSteps` | 1 | switch | remote+adb | `NamingDials.kt` | a keep or slight turn of Google's off onto another road needs a step where the line does not bend, in the exit's window (4.2, Stretches); 0 counts only Google's turns that bend 45 degrees |
| `googleLatinAfterM` | 40 (`GoogleLatinNames.AFTER_M`) | 0 to 150 | remote+adb | `NamingDials.kt` | meters after a step along the line that Google's step naming its street in Latin letters may sit and still give it its Latin name (4.2, LineNamer) |
| `googleLatinBeforeM` | 120 (`GoogleLatinNames.BEFORE_M`) | 20 to 300 | remote+adb | `NamingDials.kt` | meters before a step along the line that such a Google step may sit: Google puts a turn where its slip lane begins (4.2, LineNamer); also the end of the departure's stretch left out for the same reason |
| `googleLatinDepartM` | 100 (`GoogleLatinNames.DEPART_M`) | 30 to 1000 | remote+adb | `NamingDials.kt` | meters of line the departure's street must share with a street Google names, by its departure or a step, to take that street's Latin name (4.2, LineNamer) |
| `googleLatinNames` | 1 | switch | remote+adb | `NamingDials.kt` | a step onto a street the map names in a script other than Latin, and the departure's street, record Google's Latin name for it in `Route.roadNamesLatin`, which a reader who cannot read that script sees and hears (4.2, LineNamer; 9.2); 0 leaves the map's name |
| `googleRingNotExit` | 1 | switch | remote+adb | `DirectionsDials.kt` | a step of Google's that takes a numbered exit of a junction (a roundabout named for its place) or leaves a parking lot is no exit (4.2, LineNamer); 0 leaves out only a step that says "roundabout" |
| `googleStepPoints` | 1 | switch | remote+adb | `DirectionsDials.kt` | Google's own short step list is placed step by step at each step's point on the line, between a start and an arrival (3.4); 0 places them by their share of the step meters, the last at the line's end |
| `gpsBrake` | 1 | switch | remote+adb | `VelaMapView.kt` | the drive arrow slows at the GPS speed's own trend when that brakes harder; 0 off |
| `gpsBrakeBelow` | 20 | 0 to 40 | remote+adb | `VelaMapView.kt` | m/s under which `gpsBrake` acts |
| `gyroCourse` | 1 | switch | remote+adb | `VelaMapView.kt` | the drive arrow turns with the gyroscope between fixes; 0 off. Read every 2 s |
| `gyroTrace` | unset | none | adb-only | `GyroTurn.kt` | a nav trace (a path, a file in the app's external files folder, or a trip id) whose `gyro_dps` turns the drive arrow in place of the gyroscope (gyro playback, 4.10); read when a drive starts |
| `gyroTraceAt` | unset | none | adb-only | `GyroTurn.kt` | the `elapsedRealtime` in ms at which the played trace's `t_ms` 0 falls; MockDrive sets it at a trip's first fix |
| `headLeadS` | 0.3 | 0 to 2 | remote+adb | `VelaMapView.kt` | seconds ahead of the arrow its heading is taken. Read every 2 s |
| `headWinMin` | 12 | 0 to 40 | remote+adb | `VelaMapView.kt` | meters either side of the arrow its heading's chord spans at least. Read every 2 s |
| `interstateEye` | 1 | switch | remote+adb | `NavStrings.kt` | an Interstate is said with a stressed I ("eye 80") everywhere, and "toward" before one gets no comma (9.1); 0 says "I 80", and "Interstate 80" after a comma following "toward" |
| `keepUpdating` | 1 | switch | remote+adb | `KeepUpdating.kt` | the "Keep Vela updating" notice and the "The update didn't install" message on a phone with Google's verifier (15, Keep Vela updating); 0 shows neither. The guide and the About row stay |
| `keepUpdatingNotice` | unset | 1 on, 0 off; unset or below 0 follows the date | remote+adb | `KeepUpdating.kt` | the one-time "Keep Vela updating" notice on a phone with Google's verifier; unset, it shows from `keepUpdatingNoticeFrom` on (15, Keep Vela updating) |
| `keepUpdatingNoticeFrom` | 20822 (2027-01-04) | 20454 to 22279 (2026-01-01 to 2030-12-31) | remote+adb | `KeepUpdating.kt` | the first day, in days since 1970-01-01 on the phone's calendar, that the "Keep Vela updating" notice shows while `keepUpdatingNotice` is unset (15, Keep Vela updating) |
| `keepUpdatingShow` | unset | 1 or 2, else none | adb-only | `KeepUpdating.kt` | shows the "Keep Vela updating" notice (1) or the "The update didn't install" message (2) at this launch on any phone, past every other test, and Settings > About's row as on a phone that checks (15, Keep Vela updating) |
| `lanesHeal` | 1 | switch | remote+adb | `RouteHeal.kt` | a reroute's route whose matched stretches went without lane detail is re-checked on the fast cadence and the same course with lanes replaces it (4.6, Rechecks and faster routes); 0 keeps it |
| `layerDump` | unset | text | adb-only | `MapLayerDump.kt` | each new value logs the map's layer stack once under `VelaLayers` (`scripts/map-layer-order.sh`); set before the map is created, so restart the app |
| `letterRouteJoin` | 1 | switch | remote+adb | `NavStrings.kt` | English says a route number written as one letter, a space and the number ("E 4", "A 100") as the letter and the number (9.1); 0 says a compass letter as its word and lets an "A" read as the article |
| `lightInBubble` | 1 | switch | remote+adb | `TurnCallout.kt` | the turn's light or stop sign in its blue street callout (4.9, Street callouts); 0 leaves the callout plain, stepping off the corner's sign, and the sign on the map. Read when the turn changes |
| `lineNamedFallback` | 1 | switch | remote+adb | `DirectionsDials.kt` | with the open router silent, Google's top route has its turns named from the map tiles, marked short of names (4.1); 0 sends Google's abbreviated steps |
| `lodPitch` | 30 | 20 to 90 | remote+adb | `VelaMapView.kt` | tilt in degrees past which far tiles load at a lower zoom; 90 turns tile level of detail off. Read at map creation |
| `lodRadius` | 1 | 0.5 to 4 | remote+adb | `VelaMapView.kt` | tiles around the center kept at full detail |
| `lodScale` | 6 | 1 to 10 | remote+adb | `VelaMapView.kt` | how fast detail drops with distance; higher loads fewer tiles |
| `lodShift` | 0 | -1 to 0 | remote+adb | `VelaMapView.kt` | zoom levels the tilted view's tiles are shifted down |
| `lookPastQuiet` | 1 | switch | remote+adb | `VoiceDials.kt` | a silent step (a straight-on rename) does not hold back the next step's lines, which come at that step's own distances (4.6, Guidance); 0 waits until the car reaches the silent step |
| `lowerAfterDistance` | 1 | switch | remote+adb | `NavStrings.kt` | English lowers an instruction's opening word after "In 500 feet," ("In 500 feet, turn right") (9.1); 0 keeps it as written ("In 500 feet, Turn right") |
| `matchKeepsSteps` | 1 | switch | remote+adb | `NamingDials.kt` | a stretch's match whose road pieces did not come keeps its own steps, and the tiles only name its plain turns (4.2, Steps for a stretch); 0 lets the tiles' steps replace it when they have names |
| `matchTileNameM` | 40 (`StretchNamer.TILE_NAME_M`) | 10 to 100 | remote+adb | `NamingDials.kt` | meters from such a match's bare turn a tile step of the same type may be to name it |
| `modeEtaBike` | 1 | switch | remote+adb | `MapAskDials.kt` | prefetch the bike time |
| `modeEtaDrive` | 1 | switch | remote+adb | `MapAskDials.kt` | prefetch the drive time when directions open in another mode |
| `modeEtaTransit` | 1 | switch | remote+adb | `MapAskDials.kt` | prefetch the transit time (a hidden Google page load) |
| `modeEtaWalk` | 1 | switch | remote+adb | `MapAskDials.kt` | prefetch the walk time |
| `nativeDetails` | 1 | switch | remote+adb | `MapViewModel.kt` | reads a place's details with one request; 0 from the hidden page (3.7) |
| `nativePlacePhotos` | 1 | switch | remote+adb | `MapViewModel.kt` | reads a place's first photos with one request; 0 from the hidden page |
| `nativeReviewFeed` | 0 | switch | remote+adb | `MapViewModel.kt` | 1 asks the review feed for a place's first reviews |
| `navBubblesDetached` | 0 | switch | remote+adb | `VelaMapView.kt` | 1 keeps the cross-street bubbles while the drive camera is off the car |
| `navTraceLog` | 0 | switch | adb-only | `NavTrace.kt` | writes each nav trace row to logcat (`VelaNavTrace`); read every 5 s |
| `netLog` | 0 | switch | adb-only | `CronetTransport.kt`, `VelaApp.kt` | Cronet's network log for 90 s and the WebView remote inspector |
| `noMatch` | 0 | switch | adb-only | `VelaApp.kt` | routes without the map matcher (`ValhallaRouter.matchOff`); read at launch |
| `nominatimGapMs` | 0 | 0 (off), else 1000 to 10000 | remote+adb | `OpenServiceDials.kt` | least time between two Nominatim lookups on a phone; a second caller waits its turn |
| `nominatimOff` | 0 | switch | remote+adb | `OpenServiceDials.kt` | no reverse lookup; each caller gets null, as from a failed lookup |
| `northUpSlide` | 1 | switch | remote+adb | `NavFraming.kt` | north-up with Zoom to the next turn, the arrow slides away from the next turn so the zoom stays closer; 0 keeps it in the middle (4.7, Framing). Read every frame |
| `northUpSlideBehind` | 100 (`SLIDE_BEHIND_DP`) | 48 to 400 | remote+adb | `NavFraming.kt` | dp of map the north-up slide keeps behind the arrow, to the first chrome or map edge the way it slid (4.7) |
| `northUpSlideDeg` | 20 (`SLIDE_DEAD_DEG`) | 5 to 90 | remote+adb | `NavFraming.kt` | degrees the bearing to the same next turn moves before the north-up slide is solved again (4.7) |
| `northUpSlideMax` | 160 (`SLIDE_MAX_DP`) | 0 to 400 | remote+adb | `NavFraming.kt` | the most the north-up slide moves the arrow, dp; 0 keeps it in the middle (4.7) |
| `noticeCheckMin` | 15 | 0 (launch only), else 1 to 1440 | remote+adb | `MapViewModel.kt` | minutes between two looks at the settings file for notices while Vela is on screen; only its notices are taken before the next launch (11, `notices`) |
| `obfFerry` | 1 | switch | remote+adb | `ObfRouteEngine.kt` | the on-phone router's ferry leg is a "Take the ferry" step where the route boards and a continue where it leaves (4.5, Engine rules); 0 keeps OsmAnd's own turns there |
| `offline` | 0 | switch | adb-only | `MapViewModel.kt` | the app takes itself to be offline, to try the offline search and geocoder |
| `offlineCachedStreets` | 1 | switch | remote+adb | `MapViewModel.kt`, `CarMapRenderer.kt` | offline with no downloaded region in view, the map keeps its streamed source, so MapLibre's tile cache draws the streets seen online (7.2, Basemap, offline); 0 mounts the world file there at every zoom, on the phone and the car |
| `offlineCachedStreetsZoom` | 8 (`MapViewModel.OFFLINE_WORLD_BELOW_ZOOM`) | 0 to 22 | remote+adb | `MapViewModel.kt`, `CarMapRenderer.kt` | under this camera zoom the world file still mounts where `offlineCachedStreets` keeps the streamed source, on the phone and the car; 0 never, 22 always |
| `offlineFarKm` | 300 (`OfflineFar.MAX_KM`) | 0 to 20000 | remote+adb | `OfflineFar.kt` | offline search keeps a row this far or farther from the point searched only when its name is the query as typed (5.6); 0 keeps every row |
| `offlineJoinRegions` | 1 | switch | remote+adb | `MapViewModel.kt` | offline with several downloaded regions on screen, the map draws them together through the file-tile hook and joins the tiles across a border (7.2, Basemap, offline); 0 mounts one region at a time |
| `offLineRecheckM` | 300 | 100 to 1500 | remote+adb | `RecheckDials.kt` | a route off Google's line still re-checks this near the end while its fast heal lasts |
| `onewayTwins` | 1 | switch, above 0 | adb-only | `VelaMapView.kt` | one-way roads drawn on a twin layer; 0 for the single layer |
| `openFarNameAlone` | 1 | switch | remote+adb | `OpenFarName.kt` | without Google, close in, Photon's first hit opens on its own when it is named as typed, is a settlement or an area, and is far from the view, and an area opened on its own, close in or over a wide view, is framed whole by its box or its kind (5.6, Without Google); 0 lists it, and a wide view's area opens as any place |
| `openFarNameKm` | 40 (`OpenFarName.MIN_KM`) | 0 to 2000 | remote+adb | `OpenFarName.kt` | the least distance from the view's center at which `openFarNameAlone` opens a hit, and within which one of Vela's own places named as typed keeps the list; the view's height counts when it is more (5.6) |
| `openGenericBlockTop` | 3 | 0 to 50 | remote+adb | `VelaMapView.kt` | a generic place (default, health) keeps its icon only in its block's top this many (5.3) |
| `openGenericHideRank` | 120 (`GENERIC_HIDE_RANK`) | 10 to 1000 | remote+adb | `VelaMapView.kt` | a generic place ranked past this in its 400 m cell is not drawn |
| `openGenericMinProminence` | 4 | 0 to 15 | remote+adb | `VelaMapView.kt` | a generic place this prominent is exempt from both generic rules |
| `openIconCapClose` | 16 | 1 to 100 | remote+adb | `VelaMapView.kt` | icons per block from z18.5 |
| `openIconCapMax` | 40 | 1 to 200 | remote+adb | `VelaMapView.kt` | icons per block from z19.5 |
| `openIconCapNear` | 8 | 1 to 100 | remote+adb | `VelaMapView.kt` | icons per block from z17.5 |
| `openLabelCap` | 20 | 1 to 100 | remote+adb | `VelaMapView.kt` | names kept per 400 m cell from z17.5 |
| `openNameLead` | 1 | switch | remote+adb | `MapViewModel.kt` | without Google, a name search asks Photon beside Vela's own places and lists Photon's first hit and its hits named as typed first (5.6, Without Google); 0 asks Photon after them, answers a name they find near the view from them alone, and lists them first |
| `openPromZ16` | 5.5 | 0 to 15 | remote+adb | `VelaMapView.kt` | a place this prominent gets its icon at z16 whatever its rank |
| `openPromZ17` | 5 | 0 to 15 | remote+adb | `VelaMapView.kt` | the same at z17 |
| `openRankZ16` | 3 | 0 to 50 | remote+adb | `VelaMapView.kt` | the top this many per 400 m cell get icons at z16 |
| `openRankZ17` | 8 | 0 to 50 | remote+adb | `VelaMapView.kt` | the same at z17 |
| `openRouterDown` | 0 | switch | adb-only | `VelaApp.kt` | takes OSRM and Valhalla as down, to try the fallbacks; read at launch |
| `openRouterOff` | 0 | switch | remote+adb | `OpenServiceDials.kt` | what the adb hook `openRouterDown` does: the open router's route for a trip answers nothing, so the route comes from Google or the downloaded region (other OSRM and all Valhalla requests still go out) |
| `openSearchWaitMs` | 6000 (`OpenSearchWait.WAIT_MS`) | 1000 to 12000 ms | remote+adb | `OpenSearchWait.kt` | the longest a phone search without Google, a search Google refused, on the phone or the car, or a car search whose Google reply failed, waits for the open search (Photon) before it answers without it (5.6) |
| `openSoon` | 1 | switch | remote+adb | `PlaceContent.kt` | Settings > Search "Include places opening soon" is offered; 0 hides it and leaves it out of the settings search, and the Open now filter and default go back to open places and Google's open now answer (5.6) |
| `openSoonFew` | 10 | 0 (never) to 60 | remote+adb | `PlaceContent.kt` | with "Include places opening soon" on, when fewer of Google's plain answer than this pass the Open now filter, Google's open now answer joins it (5.6) |
| `openSoonMin` | 30 | 5 to 120 | remote+adb | `PlaceContent.kt` | minutes ahead a closed place may open in and still pass the Open now filter with "Include places opening soon" on (5.6) |
| `osmComplexM` | 160 (`OsmStations.COMPLEX_M`) | 0 to 400 | remote+adb | `OpenServiceDials.kt` | meters between the outlines of two OSM stations whose names say one station, for them to be one icon (8, Stations from OSM) |
| `osmStations` | 0 | switch | remote+adb | `OpenServiceDials.kt`, `OsmStationFiles.kt` | station stops join the OSM station a downloaded station table places them in, one icon per OSM station complex under OSM's name (8, Stations from OSM); 0 groups by the feed rules alone and downloads no table |
| `osrmTries` | 3 | 1 to 3 | remote+adb | `OpenServiceDials.kt` | cap on the tries of every OSRM route request (a reroute's 1 stays 1) |
| `overlayCoverFrac` | 0.18 | none | remote+adb | `VelaMapView.kt` | share of probe points on an OSM building above which the building overlay hides (6.4) |
| `overlayProbeSlowMs` | 50 | 5 to 2000 ms | remote+adb | `VelaMapView.kt` | a building-overlay probe that waits longer on the render thread stops its run, and the next waits 10 s (6.4) |
| `overpassCooldownSec` | 60 | 0 to 3600, 0 = no cooldown | remote+adb | `OpenServiceDials.kt` | after every mirror answered 429 or 5xx, no Overpass request for this long (a network error or timeout starts none) |
| `overpassOff` | 0 | switch | remote+adb | `OpenServiceDials.kt` | no Overpass request; every caller gets null, as when every mirror failed |
| `paintedRoads` | 0 | 1 or 2, else off | adb-only | `VelaMapView.kt` | the painted-roads test layers: 1 the baked file, 2 built on the phone |
| `parkBtMovingSec` | 5 (`ParkWatch.MOVING_FRESH_S`) | 1 to 120 | remote+adb | `AutoParking.kt` | a moving fix of Vela's this fresh when the car's Bluetooth drops is a glitch mid-drive and saves nothing; an older one leaves it to a new fix |
| `parkBtTest` | 0 | switch | adb-only | `CarBluetoothReceiver.kt` | lets a test broadcast run the parking save path |
| `photoDatesRpc` | 1 | switch | remote+adb | `MapViewModel.kt` | 0 stops the request for a place's photo dates |
| `photosCacheSec` | 21600 | 60 to 86400 | remote+adb | `MapAskDials.kt` | how long a place's photos are reused before a reopen asks again |
| `pickedOnLine` | 1 | switch | remote+adb | `DirectionsDials.kt` | one of Google's other routes, picked or leading a drive's answer, is built on its own line as the top route is (4.2, `nameRoute`); 0 snaps the open router through it first |
| `pinchStartInch` | 0.1 | 0.02 to 0.5 | remote+adb | `MapZoomGestures.kt` | span change, in inches, before a pinch zooms |
| `placeDictionary` | 1 | switch | remote+adb | `PlaceDictionary.kt` | an English voice speaks with the app's place-name dictionary; 0 restores the voice's own. Read at voice load (9.1) |
| `placeRetryMs` | 2500 | the wait 0 to 20 s | remote+adb | `MapViewModel.kt` | wait before a place load's second try |
| `placeRetryStepMs` | 1000 | the wait 0 to 20 s | remote+adb | `MapViewModel.kt` | added to the wait for each further try |
| `placesOneSetRev` | 20260923 | none | remote+adb | `MapViewModel.kt` | a places archive this new or newer hides the basemap's own points |
| `placeTries` | 3 | 1 to 5 | remote+adb | `MapViewModel.kt` | tries per place load while Settings retries them |
| `poorStart` | 1 | switch | remote+adb | `PoorStart.kt` | a drive whose route was planned from no fix or a poor one says nothing until a good fix places the car, and plans again at once from a good fix off its line (4.6, Rerouting); 0 starts it as a route planned from a good fix |
| `poorStartAccM` | 100 (`PoorStart.POOR_ACC_M`) | 50 to 2000 | remote+adb | `PoorStart.kt` | a route planned from a fix wider than this is planned from a poor fix |
| `poorStartAsks` | 3 (`PoorStart.ASKS`) | 1 to 10 | remote+adb | `PoorStart.kt` | replans a poor start asks before a failed one lets the old route speak |
| `poorStartGoodM` | 25 (`PoorStart.GOOD_ACC_M`) | 5 to 50 | remote+adb | `PoorStart.kt` | a fix this good or better places the car for a poor start |
| `poorStartOffM` | 40 (`PoorStart.OFF_M`) | 10 to 300 | remote+adb | `PoorStart.kt` | a good fix farther than this plus its own accuracy from the line plans a poor start again |
| `poorStartWaitFixes` | 30 (`PoorStart.WAIT_FIXES`) | 5 to 300 | remote+adb | `PoorStart.kt` | fixes a poor start waits for a good one before its route speaks anyway |
| `provinceHighway` | 1 | switch | remote+adb | `NavStrings.kt` | English says a Canadian province's route as "Highway 401", Quebec's as "Route 132" (9.1); 0 says "State Route" |
| `puckGestureSwap` | 0 | switch, not 0 | adb-only | `VelaMapView.kt` | swaps to the map's own arrow symbol during gestures; read once per drive |
| `puckPassByHeading` | 1 | switch | remote+adb | `VelaMapView.kt` | a fix against the nearest pass of a street the route drives both ways is drawn on the pass that runs its way (4.7, the drawn arrow); 0 frees the arrow as for a wrong turn |
| `puckPassTieM` | 8 (`PUCK_PASS_TIE_M`) | 0 to 30 | remote+adb | `VelaMapView.kt` | how much farther than the nearest point the pass that runs the car's way may be |
| `quickZoomDeadDp` | 20 | 0 to 80 | remote+adb | `MapZoomGestures.kt` | drag in dp before the one-finger zoom starts |
| `quickZoomPerHeight` | 4 | 1 to 10 | remote+adb | `MapZoomGestures.kt` | one-finger zoom levels per map height of drag |
| `recheckSec` | 120 (`RECHECK_INTERVAL_MS`) | 60 to 600 | remote+adb | `RecheckDials.kt` | a drive's re-check interval before its 25% spread (4.6) |
| `renameCurveOnly` | 1 | switch | remote+adb | `RouteGeometry.kt`, `ValhallaRouter.kt` | a rename, or the map matcher's turn onto a road of another name, at a node no other road the car may enter meets stays a silent rename however the road bends (4.2); 0 says it as a turn again |
| `renameSlightMaxDeg` | 45 | 10 to 59 | remote+adb | `RouteGeometry.kt` | the most that slight bend may turn and still be a rename (4.2) |
| `renameSlightQuiet` | 1 | switch | remote+adb | `RouteGeometry.kt`, `ValhallaRouter.kt` | the map matcher's slight bend onto a road of another name, with no road going on ahead, is a silent rename (4.2); 0 says "Turn slight left onto" |
| `replayLive` | 0 | switch, above 0 | adb-only | `NavController.kt` | a trip replay reroutes live (re-drive, 4.10) |
| `reviewsCacheSec` | 21600 | 60 to 86400 | remote+adb | `MapAskDials.kt` | how long a place's first reviews are reused |
| `roadEdge` | 1 | switch, above 0 | remote+adb | `VelaMapView.kt` | road edges |
| `roadHeading` | 0 | switch | remote+adb | `RoadHeadingDials.kt` | with no route, the direction of the road the fix snaps onto turns the view and the arrow on the phone and the car screen in place of the GPS course (4.7, Free-drive follow, Road heading; 10.6) |
| `roadHeadingBendDeg` | 30 (`RoadSnap.HEADING_BEND_DEG`) | 5 to 90 | remote+adb | `RoadHeadingDials.kt` | a vertex where the line turns more than this, over the stretch on either side of it, ends the stretch the road's direction is fitted over |
| `roadHeadingHoldDeg` | 10 (`RoadSnap.HEADING_HOLD_DEG`) | 0 to 35 | remote+adb | `RoadHeadingDials.kt` | a course within this of the road's direction gives the road's direction |
| `roadHeadingLeaveDeg` | 25 (`RoadSnap.HEADING_LEAVE_DEG`) | `roadHeadingHoldDeg` to 35 | remote+adb | `RoadHeadingDials.kt` | a course this far off the road's direction gives the course (a turn); between the two a straight blend |
| `roadHeadingSpanM` | 40 (`RoadSnap.HEADING_SPAN_M`) | 0 to 200 | remote+adb | `RoadHeadingDials.kt` | meters of line, centered on the car, the road's direction is fitted over; 0 takes the one piece under the car |
| `roadNameSpacing` | 140 | none | adb-only | `VelaMapView.kt` | street-name spacing in px up to z16 |
| `roadNameSpacingClose` | 300 | not under `roadNameSpacing` | adb-only | `VelaMapView.kt` | street-name spacing at z18 |
| `roadNameSpacingMax` | 1500 | not under `roadNameSpacingClose` | adb-only | `VelaMapView.kt` | street-name spacing at z21 |
| `roadSnapOff` | 0 | switch | remote+adb | `VelaMapView.kt` | 1 stops moving the fix onto the road on a drive with no route (`RoadSnap`) |
| `roadSnapSlowMs` | 100 (`RoadSnapQuery.SLOW_MS`) | 20 to 5000 | remote+adb | `RoadSnapQuery.kt` | a road query for the no-route snap that waited longer than this on the render thread holds the next one off for 10 s (4.7, Free-drive follow) |
| `roadWidthScale` | 1 | 0 to 3 | remote+adb | `VelaMapView.kt` | scales road, route and alternate widths in meters; 0 leaves the base curves |
| `routeIdDigits` | 5 (`ROUTE_ID_DIGITS`) | 0, or 5 to 12 | remote+adb | `RouteRef.kt` | a ref whose number runs to this many digits is a road's ID and no route: no shield, pill or spoken number (4.6); 0 turns the rule off |
| `routeOutline` | 1 | switch, above 0 | remote+adb | `VelaMapView.kt` | route outlines; read at style load |
| `searchRefusalHoldS` | 60 (`SearchRefusal.HOLD_S`) | 0 to 600 | remote+adb | `SearchRefusal.kt` | seconds after Google refuses a search that no search request goes to Google and the open search answers (5.6); 0 asks again at the next search |
| `searchRefusals` | 1 | switch | remote+adb | `SearchRefusal.kt` | a search, suggestion or next page Google refuses (`GoogleRefusal`) is not asked again, starts the hold, and the open search answers (5.6); 0 reads a refusal as a failed reply |
| `searchRefusalSim` | 0 | 1 to 3 | adb-only | `SearchRefusalSim.kt` | answers Google's search and autocomplete on the phone as a refusal and sends nothing: 1 HTTP 429, 2 the sorry page, 3 the consent wall (5.6) |
| `session400Sim` | 0 | 0 to 5 | adb-only | `Session400Sim.kt` | answers the next n searches typed after it is set with HTTP 400 on the phone and sends nothing; 0, then n again, arms it again (3.6, Sessions) |
| `sessionHeal400` | 1 | switch | remote+adb | `SessionHeal.kt` | a search, suggestion, nearby-places search, place details, dropped-pin lookup or directions request answered HTTP 400 starts a new Google session and is asked once more (3.6, Sessions); 0 reads the 400 as drift |
| `sessionHealGapMin` | 10 (`SessionHeal.GAP_MIN`) | 1 to 1440 | remote+adb | `SessionHeal.kt` | minutes between two new sessions started after a 400; a 400 within it is drift |
| `speedSignByRegion` | 1 | switch | remote+adb | `RegionRules.kt` | the speed limit is the American rectangle only when the phone's region is the US or a US territory, the red ring elsewhere, the UK's miles included (10.2); 0 draws the rectangle with miles and the ring with kilometers |
| `startJoin` | 1 | switch | remote+adb | `StartJoin.kt` | a drive started off its route's line (a parking lot) is not rerouted until it has reached the line or gone another way (4.6, Rerouting); 0 counts off-route fixes from the first |
| `startJoinAccM` | 20 (`StartJoin.FIRST_ACC_M`) | 5 to 50 | remote+adb | `StartJoin.kt` | a first fix wider than this does not say whether the drive starts on its line; the first one this good does |
| `startJoinAwayM` | 300 (`StartJoin.AWAY_M`) | 100 to 1000 | remote+adb | `StartJoin.kt` | a car this much farther from the route's first point than where it started, in a straight line, has gone another way |
| `startJoinFarGainM` | 90 (`StartJoin.FAR_GAIN_M`) | `startJoinGainM` to 500 | remote+adb | `StartJoin.kt` | a car this much farther from the line than the nearest it came has gone another way at any speed |
| `startJoinFirstFixes` | 5 (`StartJoin.FIRST_FIXES`) | 1 to 30 | remote+adb | `StartJoin.kt` | the first good fix says whether the drive starts on its line only within this many fixes of the start |
| `startJoinGainM` | 40 (`StartJoin.AWAY_GAIN_M`) | 10 to 300 | remote+adb | `StartJoin.kt` | a car at `startJoinMps` this much farther from the line than the nearest it came has gone another way |
| `startJoinM` | 20 (`StartJoin.JOIN_M`) | 5 to 60 | remote+adb | `StartJoin.kt` | a first fix farther than this from the line starts the drive unjoined; within it, moving the line's way, the car has reached the route |
| `startJoinMps` | 8 (`StartJoin.AWAY_MPS`) | 3 to 30 | remote+adb | `StartJoin.kt` | road speed: a first fix this fast starts on the route, and a car this fast `startJoinGainM` farther from the line than its nearest has gone another way |
| `startJoinS` | 90 (`StartJoin.GRACE_S`) | 10 to 300 | remote+adb | `StartJoin.kt` | fixes (a second each) the car has to reach the line before the off-route rules come back |
| `startJoinWrongDeg` | 120 (`StartJoin.WRONG_WAY_DEG`) | 90 to 170 | remote+adb | `StartJoin.kt` | a course this far or more off the line's way, inside the off-route corridor at the heading term's speed, counts toward a wrong way beside the street |
| `startJoinWrongFixes` | 2 (`StartJoin.WRONG_WAY_FIXES`) | 1 to 10 | remote+adb | `StartJoin.kt` | fixes in a row of that which end the start's wait: a wrong way, not a lot (4.6, Rerouting) |
| `startQuiet` | 1 | switch | remote+adb | `StartJoin.kt` | a reroute asked before the car has been on its route, in the first `startJoinS` plus 10 fixes of a drive, plans again quietly, once per start: no chime, no "Rerouting" (4.6, Rerouting); 0 announces it |
| `stateRouteKnownCodes` | 1 | switch | remote+adb | `NavStrings.kt` | English says a hyphenated route number as "State Route" only for a US state or Canadian province code (9.1); 0 does it for any two capitals ("AP-7") |
| `stationNameMatch` | 1 | switch | remote+adb | `OpenServiceDials.kt` | two stations of different transit feeds within 160 m are one icon when their names nest, and an intercity stop named for its city joins the nearest station within 200 m (8, Stops and boards); 0 joins stations on an equal station key or a shared station code only |
| `stepsByLeg` | 1 | switch | remote+adb | `NavEngine.kt` | a route cut at its stops places each leg's steps on that leg's stretch of the line, for the drive, `StepFit` and the turn arrows (4.6, Progress and off route); 0 places them on the whole line |
| `stepsByLength` | 1 | switch | remote+adb | `NavEngine.kt` | each step after a route's or a leg's first is scored from where the step lengths put it, the step before's mark plus its length scaled to the line, so a route that drives a road twice keeps each turn on its own pass, for the drive, `StepFit` and the turn arrows (4.6, Progress and off route); 0 takes the nearest pass past the step before |
| `stepsByLengthCm` | 2 (`NavEngine.STEPS_BY_LENGTH_CM`) | 0.5 to 20 | remote+adb | `NavEngine.kt` | centimeters a pass farther from where the step lengths put a step must be nearer the step's point, per meter, to win |
| `stepsByLengthSlack` | 0.5 (`NavEngine.STEPS_BY_LENGTH_SLACK`) | 0.05 to 1 | remote+adb | `NavEngine.kt` | steps whose lengths add up to farther than this share of the line's length from it are placed without them |
| `stepsByNumber` | 1 | switch | remote+adb | `RouteRef.kt` | a direction names an Interstate or a named freeway by its number ("Merge onto I 80", 10.2, Drive chrome); 0 says its name |
| `stopBarUnmarked` | 1 | switch | remote+adb | `NavEngine.kt` | a next stop with no mark on the route gives the drive bar its time and distance to the end of its leg, or to the nearest point of the line within 250 m (4.4, During a drive); 0 leaves the bar on the whole trip |
| `stopDepartOnLine` | 1 | switch | remote+adb | `StopLegs.kt` | a leg after a stop departs on the road Google's line leaves on when the open router's leg starts on another road and turns onto it (4.4, Trips with stops on Google's line); 0 keeps the open router's departure |
| `stopFirst` | 1 | switch | remote+adb | `NavSession.kt` | a step `stopFirstGapM` or more past the next stop says nothing until the stop is reached, and the turn card shows the stop (4.6, Guidance); 0 off |
| `stopFirstGapM` | 100 (`NavEngine.STOP_FIRST_GAP_M`) | 0 to 1000 | remote+adb | `NavSession.kt` | meters past the stop a step must be to wait for it |
| `stopMarksByLeg` | 1 | switch | remote+adb | `NavEngine.kt` | a stop's mark is the point nearest its pin near the end of its own leg when the route has one leg time per leg; 0 takes the nearest pass of the whole line |
| `stopNoRoadPastM` | 5 (`RouteGeometry.STOP_NO_ROAD_PAST_M`) | 0 to 5 | remote+adb | `RouteGeometry.kt` | meters past the corner a stop sign with no known road still makes the turn one at a stop sign (4.6, Guidance); 1.5 was the old limit |
| `stopSettle` | 1 | switch | remote+adb | `VelaMapView.kt` | at a stop the drive arrow settles back onto the median fix; 0 off |
| `stopSettleMin` | 4 | 1 to 20 | remote+adb | `VelaMapView.kt` | meters the arrow must be past that fix before it settles |
| `stopsGoogleLine` | 1 | switch | remote+adb | `DirectionsDials.kt` | a drive with stops follows Google's line leg by leg when Google's route passes every stop (4.4, Trips with stops on Google's line); 0 keeps the open router's route through the stops |
| `stopsTurnRound` | 1 | switch | remote+adb | `DirectionsDials.kt` | a reroute through stops sets Google's route through them aside for the open router's when Google's turns the car round and the open router's turns it round less for little more (4.4); 0 takes Google's whichever way it starts |
| `streamLimits` | 0 | exactly 1 | adb-only | `MapViewModel.kt` | reads the streamed speed limits even over a downloaded region |
| `suggestDebounceMs` | 320 | 150 to 1500 | remote+adb | `MapAskDials.kt` | autocomplete is asked once typing pauses this long |
| `suggestMinChars` | 2 | 2 to 5 | remote+adb | `MapAskDials.kt` | autocomplete is asked from this many characters; local matches still start at 2 |
| `suggestNearFirst` | 1 | switch | remote+adb | `SuggestNearFirst.kt` | a chain's autocomplete rows near the view lead its far ones (5.6, Suggestions and addresses); 0 keeps Google's order |
| `suggestNearKm` | 80 (`SuggestNearFirst.NEAR_KM`) | 10 to 1000 | remote+adb | `SuggestNearFirst.kt` | km from the view's center an autocomplete row is near |
| `suggestNearSpans` | 1 (`SuggestNearFirst.NEAR_SPANS`) | 0 to 5 | remote+adb | `SuggestNearFirst.kt` | window heights from the view's center a row is also near, when that is more than `suggestNearKm` |
| `synthThreads` | 2 | 1 to 4 | adb-only | `PiperSynth.kt` | speech synthesis threads; read at engine load |
| `takeoutGapMs` | 400 | 250 to 5000 | remote+adb | `MapAskDials.kt` | gap between two Google lookups of a Takeout import |
| `tileGoogleKeepClearM` | 150 (`LineNamer.GOOGLE_KEEP_CLEAR_M`) | 30 to 400 | remote+adb | `NamingDials.kt` | meters from every other step of the tiles such a keep must be |
| `tileGoogleKeeps` | 1 | switch | remote+adb | `NamingDials.kt` | the tiles say Google's keep or slight turn where one highway hands over to another with no link road and too little bend for a turn (4.2, LineNamer); 0 leaves such a split unsaid |
| `towardJoin` | 1 | switch | remote+adb | `SpeechText.kt` | 1 keeps the comma before "toward" inside the neural voice's phrase; 0 makes "toward ..." a phrase of its own (9.1) |
| `trafficHeavyDelaySec` | 300 (`TrafficGrade.HEAVY_DELAY_S`) | 0 to 1800, not under `trafficModerateDelaySec` | remote+adb | `TrafficGrade.kt` | seconds a route's traffic must add, beside over 1.4 times its typical time, for a red time and "heavy traffic" (4.2, Traffic grade) |
| `trafficHoldM` | 1500 (`TrafficHold.NEAR_M`) | 0 to 5000 | remote+adb | `RecheckDials.kt` | how far ahead of the car a re-check's traffic is held instead of replaced (4.6); 0 turns the hold off |
| `trafficModerateDelaySec` | 120 (`TrafficGrade.MODERATE_DELAY_S`) | 0 to 900 | remote+adb | `TrafficGrade.kt` | seconds a route's traffic must add, beside over 1.15 times its typical time, for an amber time and "moderate traffic" (4.2, Traffic grade) |
| `trailingTown` | 1 | switch | remote+adb | `TrailingTown.kt` | a town named last in a search, read off page one, is searched over as for "near" (5.6); 0 searches as typed |
| `trailingTownHereKm` | 5 (`TrailingTown.HERE_KM`) | 0 to 50 | remote+adb | `TrailingTown.kt` | a result in the town this close to the user (or the view's center) keeps the search around the user; 0 never |
| `trailingTownHits` | 1 (`TrailingTown.MIN_HITS`) | 1 to 20 | remote+adb | `TrailingTown.kt` | results of page one whose address town is the trailing words, needed to read them as a town |
| `trailingTownKm` | 50 (`TrailingTown.TOWN_KM`) | 5 to 300 | remote+adb | `TrailingTown.kt` | the town Google answers the lookup with must be this close to one of those results |
| `trailingTownNameShare` | 0.25 (`TrailingTown.NAME_SHARE`) | 0 to 1 | remote+adb | `TrailingTown.kt` | at this share of page one's names carrying the trailing words they are part of a name, not a town; 0 never reads a town |
| `trailingTownWords` | 3 (`TrailingTown.MAX_WORDS`) | 1 to 4 | remote+adb | `TrailingTown.kt` | the most words a trailing town may have |
| `transitAppLanguage` | 1 | switch | remote+adb | `WebDirectionsFetcher.kt` | transit directions in the app's language; 0 in English |
| `transitHl` | unset | text | adb-only | `WebDirectionsFetcher.kt` | forces one language for transit directions |
| `transitLineCells` | 24 | 4 to 48 | remote+adb | `OpenServiceDials.kt` | transit line grid cells a view takes |
| `transitLineConcurrency` | 3 | 1 to 6 | remote+adb | `OpenServiceDials.kt` | transit line cells asked at once |
| `transitLineCutM` | 50 (`Transitous.CUT_M`) | 0 to 200 | remote+adb | `OpenServiceDials.kt` | meters within which a transit line piece over the detour limit must pass its two stops to be cut down to the track between them, at most a quarter of their distance (8, Lines on the map); 0 never cuts |
| `transitLineDetour` | 1 | switch | remote+adb | `OpenServiceDials.kt` | a transit line piece over the detour limit is cut down to its stops, or drawn straight (metro) or left out (trains) (8, Lines on the map); 0 draws it as sent |
| `transitLineDetourM` | 500 (`Transitous.DETOUR_M`) | 0 to 5000 | remote+adb | `OpenServiceDials.kt` | meters a transit line piece may run beyond `transitLineDetourX` times the straight line between its ends |
| `transitLineDetourX` | 2 (`Transitous.DETOUR_X`) | 1.2 to 10 | remote+adb | `OpenServiceDials.kt` | times the straight line between its ends a transit line piece may run, plus `transitLineDetourM` |
| `transitLinePieces` | 1 | switch | remote+adb | `OpenServiceDials.kt` | one transit line piece per line and stop pair, in a cell and across the view's cells (8, Lines on the map); 0 draws every run pattern's piece |
| `transitLineTurnBack` | 1 | switch | remote+adb | `OpenServiceDials.kt` | a point where a transit line piece turns back on itself is dropped (8, Lines on the map); 0 keeps it |
| `transitLineTurnBackDeg` | 160 (`Transitous.TURN_BACK_DEG`) | 120 to 179 | remote+adb | `OpenServiceDials.kt` | degrees a transit line piece must turn at a point for the point to be a turn-back |
| `transitousOff` | 0 | switch | remote+adb | `OpenServiceDials.kt` | no Transitous request; each call answers as a failed one |
| `transitStopsMinZoom` | 15 | 15 to 18 | remote+adb | `OpenServiceDials.kt` | zoom transit stops are fetched from (the layer draws from 15, so it can only be raised) |
| `tunnelHoldScaled` | 1 | switch | remote+adb | `NavController.kt` | blind travel in a tunnel holds short of `NavEngine.atTurnM` at its speed as well as 15 m short of the next turn, so it never says that turn or moves the step on (4.6, Tunnels); 0 holds only the 15 m |
| `turnArrowsByLeg` | 1 | switch | remote+adb | `TurnArrows.kt` | the turn arrows end at the next stop (6.3, Turn arrows); 0 draws every turn ahead |
| `turnBansOff` | 0 | switch | adb-only | `VelaApp.kt` | keeps Google's turns where both open routers find them banned (`TurnBans`); read at launch |
| `turnBanSpliceMaxM` | 1500 (`SPLICE_MAX_EXTRA_M`) | none | adb-only | `VelaApp.kt` | meters a way round may add before it replaces a banned turn; read at launch |
| `turnCardGlyphDp` | 16 (`TURN_CARD_GLYPH_DP`) | 10 to 18 | adb-only | `VelaMapView.kt` | the light's housing or the stop sign's red field in the turn's street callout, dp, its white ring and outline on top; read when the callout is drawn |
| `turnDeclutter` | 1 | switch, not 0 | adb-only | `VelaMapView.kt` | 0 never hides layers in turns or gestures, for A/B; read once per drive |
| `turnZoomMin` | 12 (`ZOOM_TURN_MIN`) | 8 to 15.5 | remote+adb | `NavFraming.kt` | floor of Zoom to the next turn when the user picked none; read every frame (4.7) |
| `ukEnglish` | 1 | switch | remote+adb | `RegionRules.kt` | on a phone whose region is GB, English says yards and "a quarter of a mile", the card and the car show yards, and a numbered exit is said as its junction (4.6); 0 says feet and exits as in the US |
| `unlocatedPlaces` | 1 | switch | remote+adb | `SearchParser.kt` | a business with no address and no country, and a phone or a website, hides its address: no pin, no distance, no Directions (3.2, Shape rules); 0 keeps Google's stand-in point |
| `useCronet` | 1 | switch | remote+adb | `CronetTransport.kt` | 0 sends Google requests over OkHttp instead of Cronet |
| `uturnSpurM` | 60 (`HybridRoute.SPUR_M`) | 0 to 150 | remote+adb | `HybridRoute.kt` | a matched turn right after a dropped U-turn whose way back is at most this many meters takes the side Google's line bends to (4.2, Stitch); 0 turns it off |
| `valhallaTries` | 2 | 1 to 3 | remote+adb | `OpenServiceDials.kt` | tries of a planning Valhalla bike route (a reroute makes 1) |
| `voiceText` | unset | text | adb-only | `MapViewModel.kt` | dictation returns these words as heard |
| `walkDistanceOnly` | 1 | switch | remote+adb | `WalkDials.kt` | a walk leaves its route by distance only: the course never counts against it (4.6, Progress and off route); 0 counts the course from the walking floor, as a ride's |
| `walkJogM` | 25 | 5 to 40 | remote+adb | `WalkDials.kt` | a walk's turn followed within this many meters by another is one movement, dropped when the two end within 30 degrees of the way they began (4.3, Walking) |
| `walkJogs` | 1 | switch | remote+adb | `WalkDials.kt` | folds a walk's crossing between two sidewalks (`walkJogM`) into the movement it is (4.3, Walking); 0 keeps the open router's two turns |
| `walkLightCues` | 1 | switch | remote+adb | `WalkDials.kt` | a walk looks up and says no traffic lights or stop signs and never asks Overpass for them (4.6, Guidance); drives and rides keep them; 0 gives a walk them too |
| `walkOpenNamed` | 1 | switch | remote+adb | `WalkDials.kt` | names the open foot router's walk from the map tiles when that names more of its turns (4.3, Walking); 0 keeps the router's names |
| `walkOpenNameMs` | 3000 | 300 to 8000 | remote+adb | `WalkDials.kt` | how long a planned walk waits for the tiles that name it, ms |
| `walkOpenNameUrgentMs` | 1500 | 300 to 8000 | remote+adb | `WalkDials.kt` | the same on a reroute, ms |
| `walkShortBands` | 1 | switch | remote+adb | `WalkDials.kt` | a walk's approach lines and "then" take a GPX ride's distances, 150 m and 50 m floors and 60 m, and no early "then" (4.6, Guidance); 0 gives a walk a car's |
| `walkStartPass` | 1 | switch | remote+adb | `WalkDials.kt` | a walk's first fix passes, without a word, the turns the walker already stands past (4.3, Walking); 0 says the line at the turn for them |
| `walkStartPassM` | 100 | 20 to 300 | remote+adb | `WalkDials.kt` | how far along the walk its first fix is looked for, meters |
| `walkStartPassMinM` | 5 | 0 to 30 | remote+adb | `WalkDials.kt` | a turn counts as passed only this far behind the first fix, meters |
| `webProxy` | 0 | switch | remote+adb | `WebProxy.kt` | 1 sends a hidden Google page's requests from the app (3.6) |
| `webProxyBlockLogs` | -1 | below 0 follows Settings | remote+adb | `WebProxy.kt` | 1 blocks a page's telemetry, 0 lets it through; below 0 the Privacy setting decides |
| `webProxyPosts` | 1 | switch | remote+adb | `WebProxy.kt` | the proxy also takes a page's POSTs |
| `xlabelFixed` | 0 | switch | adb-only | `VelaMapView.kt` | cross-street bubbles at fixed meters at every zoom, for A/B |
