<p align="center">
  <img src="docs/atlas-icon.png" width="96" alt="Atlas Map app icon">
</p>

# Atlas Map

Atlas Map is an **Apple Maps alternative for Android**. It’s a fork of [Vela Maps](https://github.com/PimpinPumpkin/Vela) with a new interface inspired by Apple Maps. Vela handles search, routing and turn-by-turn guidance. The search field and place details sit in a card you can reach with your thumb. Unfold your phone and the card moves to the left, leaving the rest of the screen for the map.

**[Download Atlas-Map-0.5.2.apk](https://github.com/Lockheed-Martian/Atlas-Map/releases/download/v0.5.2/Atlas-Map-0.5.2.apk)** · [Release notes](https://github.com/Lockheed-Martian/Atlas-Map/releases/tag/v0.5.2) · [Build from source](docs/BUILDING.md)

<p align="center">
  <img src="docs/screenshots/phone-place.png" width="35%" alt="Ferry Building place card with directions, Go, 360° and opening hours">
  &nbsp;
  <img src="docs/screenshots/phone-split.png" width="35%" alt="Google Street View above a live map showing the direction you’re facing">
</p>

## Getting around

Tap **Search Maps** to type an address, or pull up the card to browse nearby cafés, restaurants and gas stations. Tap a place to see its details. **Directions** lets you compare routes. **Go** starts guidance.

If you’re trying to find the right entrance, tap **360°** where imagery is available. You can look around in Google Street View and still see which way you’re facing on the map below. Tap the compass to return the map to north up.

Drag the card down to see more of the map. If you use larger text, it makes room for extra rows of buttons.

<p align="center">
  <img src="docs/screenshots/fold-mini.png" width="94%" alt="Dark mode on an unfolded phone with the place card in the bottom left and all seven actions visible">
</p>

[Large text on a phone](docs/screenshots/phone-grid.png) · [Tablet layout](docs/screenshots/tablet-place.png) · [Street View in dark mode](docs/screenshots/fold-split-large.png)

## Install and update

1. On a device running **Android 8.0 or later**, download the APK from [Releases](https://github.com/Lockheed-Martian/Atlas-Map/releases/latest).
2. Open the file. If Android asks, allow your browser or file manager to install this app. You can turn that permission off afterward.
3. Choose **Install** or **Update**. On the first launch, choose which online services you want to use.

Atlas Map installs separately from Vela. To update Atlas, download the next APK here and open it over your existing installation. If Android reports a signature conflict, back up your saved places before removing anything. [Build and signing details](docs/BUILDING.md)

## Maps and privacy

Atlas is an independent Android project. It uses OpenStreetMap data and Vela’s providers. Apple doesn’t supply the maps or operate this app.

Online searches and directions can send your query, map area or trip endpoints to a provider such as Google. To change that, open **Settings → Privacy → Use Atlas Map without Google**. Street View requires Google imagery. If you’ll be out of coverage, download the map and routing data for your region in advance. [What leaves your device](PRIVACY.md)

## Feedback

[Report a problem](https://github.com/Lockheed-Martian/Atlas-Map/issues/new/choose) with your Android version, device model and the steps that led to it. For layout issues, mention your text size and which screen you used. Please hide home addresses and other personal details in screenshots.

[Contributing](CONTRIBUTING.md) · [Changes in 0.5.2](CHANGELOG.md)

## Credits and license

Atlas Map builds on the work of [PimpinPumpkin and the Vela contributors](https://github.com/PimpinPumpkin/Vela). The Atlas interface, app identity and build changes in this version are dated December 14, 2026.

The project is licensed under the [GNU General Public License, version 3](LICENSE). Map data, imagery, fonts and third-party libraries have their own terms. See [credits and notices](docs/CREDITS.md) for the upstream revisions and attribution.
