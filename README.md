![LyricCast](docs/images/LyricCast-splash.png "LyricCast")

[<img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" height="70" title="Coming soon!" alt="Get it on Google Play. Coming soon!">](https://play.google.com/store/apps/details?id=dev.thomas_kiljanczyk.lyriccast)

[![CI android](https://github.com/ThomasKiljanczykDev/LyricCast-public/actions/workflows/ci-android.yml/badge.svg)](https://github.com/ThomasKiljanczykDev/LyricCast-public/actions/workflows/ci-android.yml)
[![Buy Me a Coffee](https://img.shields.io/badge/Buy%20Me%20a%20Coffee-support-FFDD00?logo=buymeacoffee&logoColor=black)](https://buymeacoffee.com/thomas.kiljanczyk.dev)

# LyricCast

*LyricCast* is an Android application that shows song lyrics on a TV screen through Google Cast.
It is intended for churches and other organizations that project lyrics using off-the-shelf devices.
It is localized in 14 languages, with in-app language switching independent of the system locale.

# Repository

* [`android/`](android) - the Android client, described in [its README](android/README.md)
* [`GLOSSARY.md`](GLOSSARY.md) - domain terms
* [`android/docs/adr/`](android/docs/adr/README.md) - architecture decision records

# Architecture

```mermaid
%%{init: {"flowchart": {"defaultRenderer": "elk"}} }%%
flowchart LR
    subgraph androidDevice1[Android Device]
        application1[LyricCast Application]
    end

    subgraph androidDevice2[Android Device]
        application2[LyricCast Application]
    end

    subgraph googleCastDevice[Google Cast Device]
        receiverApplication[Cast receiver]
    end

    application1 -->|Nearby session| application2
    application1 -->|Cast| receiverApplication
```

# Support

If *LyricCast* helps you, you can [buy me a coffee](https://buymeacoffee.com/thomas.kiljanczyk.dev).
