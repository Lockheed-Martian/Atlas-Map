<p align="center">
  <img src="docs/orestro-maps-icon.png" width="96" alt="Orestro Maps app icon">
</p>

# Orestro Maps

[Orestro Maps](https://orestro.com/orestro-maps/) is an **Apple Maps alternative for Android**. It’s a fork of [Vela Maps](https://github.com/PimpinPumpkin/Vela) with a new interface inspired by Apple Maps. Vela handles search, routing and turn-by-turn guidance. The search field and place details sit in a card you can reach with your thumb. Unfold your phone and the card moves to the left, leaving the rest of the screen for the map.

**[Download Orestro Maps 0.6.2 for Android](https://github.com/Lockheed-Martian/Orestro-Maps/releases/download/v0.6.2/Orestro-Maps-0.6.2.apk)** · [Release notes](https://github.com/Lockheed-Martian/Orestro-Maps/releases/tag/v0.6.2) · [Build from source](docs/BUILDING.md)

<p align="center">
  <img src="docs/screenshots/phone-place.png" width="33%" alt="Ferry Building place card with directions, Go, Street View and opening hours">
  &nbsp;
  <img src="docs/screenshots/phone-guidance.png" width="33%" alt="Turn-by-turn guidance on Sansome Street with the next two turns above the map and arrival time below">
</p>

## What’s new in 0.6.2

Atlas Map is now **Orestro Maps**. If you already use Atlas Map, open the new APK and choose **Update**. You’ll keep your places, downloaded maps and settings. The map icon stays the same.

The [welcome screen](docs/screenshots/welcome-dark.png), launcher and notifications use the new name. In **Settings → About**, you can open the project website, read the release notes or report a problem on GitHub. [Full changelog](CHANGELOG.md)

## Getting around

Tap **Search Maps** to type an address, or pull up the card to browse nearby cafés, restaurants and gas stations. Tap a place to see its details. **Directions** lets you compare routes. **Go** starts guidance.

During a trip, tap the arrival time or pull up the card to see the next turns. Swipe across the turn panel to preview a maneuver, then tap it to return to live guidance. Tap the speaker to hear all directions, alerts only or nothing.

If you’re trying to find the right entrance, tap **360°** where imagery is available. You can look around in Google Street View and still see which way you’re facing on the map below. Tap the compass to return the map to north up.

Drag the card down to see more of the map. If you use larger text, it makes room for extra rows of buttons.

<p align="center">
  <img src="docs/screenshots/fold-guidance.png" width="78%" alt="Night guidance on an unfolded phone with the trip card at bottom left and the route on the right">
</p>

[Place details on a foldable](docs/screenshots/fold-mini.png) · [Street View](docs/screenshots/phone-split.png) · [Large text on a phone](docs/screenshots/phone-grid.png) · [Tablet layout](docs/screenshots/tablet-place.png) · [Street View in dark mode](docs/screenshots/fold-split-large.png)

## Install and update

1. On a device running **Android 8.0 or later**, download [Orestro-Maps-0.6.2.apk](https://github.com/Lockheed-Martian/Orestro-Maps/releases/download/v0.6.2/Orestro-Maps-0.6.2.apk). You can verify the file against [SHA256SUMS.txt](https://github.com/Lockheed-Martian/Orestro-Maps/releases/download/v0.6.2/SHA256SUMS.txt).
2. Open the file. If Android asks, allow your browser or file manager to install this app. You can turn that permission off afterward.
3. Choose **Install** or **Update**. On the first launch, choose which online services you want to use.

Orestro Maps installs separately from Vela. To update Orestro Maps, download the next APK here and open it over your existing installation. If Android reports a signature conflict, back up your saved places before removing anything. [Build and signing details](docs/BUILDING.md)

## Maps and privacy

Orestro Maps is an independent Android project. It uses OpenStreetMap data and Vela’s providers. Apple doesn’t supply the maps or operate this app.

Online searches and directions can send your query, map area or trip endpoints to a provider such as Google. To change that, open **Settings → Privacy → Use Orestro Maps without Google**. Street View requires Google imagery. If you’ll be out of coverage, download the map and routing data for your region in advance. [What leaves your device](PRIVACY.md)

## Feedback

[Report a problem](https://github.com/Lockheed-Martian/Orestro-Maps/issues/new/choose) with your Android version, device model and the steps that led to it. For layout issues, mention your text size and which screen you used. Please hide home addresses and other personal details in screenshots.

[Contributing](CONTRIBUTING.md) · [Changelog](CHANGELOG.md)

## Credits and license

Orestro Maps builds on the work of [PimpinPumpkin and the Vela contributors](https://github.com/PimpinPumpkin/Vela). Map data © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright).

The project is licensed under the [GNU General Public License, version 3](LICENSE). Map data, imagery, fonts and third-party libraries have their own terms. See [credits and notices](docs/CREDITS.md) for the upstream revisions and attribution.
