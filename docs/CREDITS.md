# Credits and notices

## Where Orestro Maps comes from

Orestro Maps is a modified version of [Vela Maps](https://github.com/PimpinPumpkin/Vela), by PimpinPumpkin and the Vela contributors. The application and core now share one upstream release, [Vela v0.5.3476](https://github.com/PimpinPumpkin/Vela/tree/v0.5.3476) at [66259de3](https://github.com/PimpinPumpkin/Vela/commit/66259de3c8ee635aaf9512f7e33952957105d42d). Orestro Maps 0.6.2 uses that release’s unmodified core module.

Orestro Maps was first released as Atlas Map. This fork changes the interface for search, place cards, Street View, route planning and turn-by-turn guidance. It keeps the original Android application ID so existing users can update in place. See the [GPLv3 license](../LICENSE).

## Maps, places and imagery

MapLibre renders the map. Map data © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright), under the Open Database License. [OpenFreeMap](https://openfreemap.org/) serves the default vector tiles.

Vela’s offline regions and overlays use OpenStreetMap, OpenAddresses and Microsoft Building Footprints. Place data includes Overture Maps (CDLA-Permissive 2.0) and AllThePlaces. Closure checks use Foursquare OS Places, OpenStreetMap and Wikidata. See the [Foursquare notice](../tools/licenses/FSQ-OS-PLACES-NOTICE.txt).

Transit information comes from Transitous and transport agencies’ GTFS feeds. UK fuel prices include public sector information licensed under the Open Government Licence v3.0, via the UK government’s Fuel Finder and [fuelfinder-archive](https://github.com/matthewgall/fuelfinder-archive). Toll information includes Highway 407 ETR and the A-25 and A-30 bridge operators’ published rates.

Satellite imagery comes from Esri World Imagery and, in some areas at close zoom, Google. Street View imagery in the screenshots is © Google. The app’s license does not cover third-party imagery. See [Vela’s map credits](https://github.com/PimpinPumpkin/Vela/blob/v0.5.3476/README.md#map-data) for the upstream notes.

## Fonts and icons

The app includes [Open Sans](../app/src/main/assets/licenses/OpenSans-OFL.txt), [Google Sans Flex](../app/src/main/assets/licenses/GoogleSansFlex-OFL.txt) and [Vazirmatn](../app/src/main/assets/licenses/OFL-Vazirmatn.txt) under the SIL Open Font License 1.1. The linked notices identify the respective copyright holders. Google Sans Flex is a trademark of Google LLC.

Orestro Maps uses custom artwork alongside Google’s [Material Icons and Material Symbols](https://github.com/google/material-design-icons), including generated paths from Material Symbols Rounded. See the [Apache License 2.0](licenses/Apache-2.0.txt).

## Build dependencies

- [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) provides the voice runtime.
- [Cronet](https://chromium.googlesource.com/chromium/src/+/main/components/cronet/) provides network transport. The [Chromium and third-party notices](licenses/Cronet.txt) are from the distributed AAR.
- [OsmAnd](https://github.com/osmandapp/OsmAnd) supplies offline routing components. See the [Vela build instructions](https://github.com/PimpinPumpkin/Vela/blob/v0.5.3476/docs/BUILDING.md) and the [checksums](../gradle/vela-inputs.sha256) for the binaries used here.

Orestro Maps is independent of Apple and Google. Apple Maps is a design reference. Neither company sponsors or endorses this project.
