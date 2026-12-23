# Contributing to Orestro Maps

For a bug report, describe what you tapped, what you expected and what appeared instead. Include the Orestro Maps version and your Android version. A public landmark works well for reproducing a search or routing issue without posting a private address.

For a change, start with the [build guide](docs/BUILDING.md). Keep a pull request focused on one problem and explain how you checked the fix. If you change the map interface, include screenshots with the same place selected before and after. Try the smaller phone layout and a wider screen, then check large text and dark mode.

The app package is `org.atlasmap.android`. The Kotlin namespaces still use `app.vela` so changes from [Vela](https://github.com/PimpinPumpkin/Vela) are easier to follow. Most interface work belongs in `app/src/main/java/app/vela/ui`. Keep changes to the shared core separate and include a test for any change in behavior.

Leave signing keys, local SDK paths and personal routes out of your commits. Contributions to Orestro Maps use the [project license](LICENSE).
