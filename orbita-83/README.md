# Orbita 83 · v6.6

An Android launcher and live wallpaper with a rotating Earth, local weather and a scrolling terminal. Tap the background to switch between 17 channels without leaving your home screen.

[**Download APK**](https://raw.githubusercontent.com/VvolodyaH/vvolodyah.github.io/main/orbita-83/Orbita83_6.6.apk) · [Android Studio ZIP](https://raw.githubusercontent.com/VvolodyaH/vvolodyah.github.io/main/orbita-83/Orbita83_6.6_AndroidStudio.zip) · [Website](https://vvolodyah.github.io/orbita-83/) · [SHA-256](SHA256SUMS.txt)

New in 6.6 • Home and the app drawer stay upright when you turn your phone. Tablets, Flex and the standalone wallpaper keep their previous rotation behavior.

## English edition

<a href="screenshots/earth.png"><img width="190" src="screenshots/earth.png" alt="Home"></a> <a href="screenshots/flex.png"><img width="190" src="screenshots/flex.png" alt="Flex preview"></a> <a href="screenshots/apps.png"><img width="190" src="screenshots/apps.png" alt="App drawer"></a> <a href="screenshots/cfg.png"><img width="190" src="screenshots/cfg.png" alt="Settings"></a>

Captured in English on an offline Android emulator. A CITY label marks the fallback location. Flex appears inside its phone preview. Live readings depend on the device, permissions and network.

## Quick start

### Choose a display

Install the APK on Android 8 or later. Open Orbita 83 and select it as your default Home app, or choose Orbita in Android’s live wallpaper picker to keep your current launcher. Italian as the primary system language enables Italian settings. Other languages use English.

### Launch an app

Swipe up on Home or Flex. Hold the background for settings. Tap a + in the first four rows to add a favorite. Search by name or sort the remaining apps by name, install date or USE. USE counts launches from Orbita on this device. Hold an icon in Other Apps for app info or uninstall options.

### Tune the console

Open CFG to select the starting channel and turn individual feeds on or off. Enable precise location for local readings. Weather and aircraft queries may send location information to their providers. Hide sensitive channels before sharing screenshots.

### Set up Flex · beta

On supported Galaxy Z Flip devices, add Orbita Flex to the Launcher widget in Good Lock’s MultiStar. Open the cover display settings in Orbita to enable automatic return. This optional mode uses overlay and usage access to detect the active launcher. One UI controls Home, the lock screen and Always On Display. Behavior varies by firmware.

## Always on the dashboard

### `RTC:00` · Device clock

The large digits show local hours and minutes. The orange pair counts seconds. The line below shows the weekday and date. The clock uses the phone’s time zone. Samsung’s Always On Display has its own clock settings.

### `DC BUS` · Battery

The percentage and segmented bar show the charge reported by Android. CHARGE means external power is charging the battery. BATT means the device is running on its battery. The bar changes color at low charge.

### `AIR / 100 KM` · Aircraft reports

The center is your last accepted position or the fallback city. The edge is 100 km away. A short tail shows the direction a flight came from. The orange contact gives its callsign or hex ID, barometric altitude in meters when available, ground speed in km/h, horizontal distance and the age of the position in seconds. MAG follows magnetic north and TRUE keeps geographic north at the top. Orbita checks adsb.lol every 45 seconds while visible, subject to daily and provider limits. The sweep is decorative. NO ECHO means no qualifying reports. STALE means the data has expired.

### `WX / DATA` · Local weather and light

Open-Meteo supplies temperature in °C, conditions, wind speed in km/h and relative humidity (RH). LIGHT is the phone’s ambient light sensor in lux, so it can change when you walk indoors. The time marks the weather update. CITY identifies the fallback location. Long names scroll across the panel.

### `SYSLOG > TTY01` · Terminal log

The command loop prints readings from the current channel, weather, aircraft, power and available sensors. Magnetic field strength is in microteslas and pressure in hPa. STEPS COUNTER shows the total since local midnight when enabled. The typing effect and hexadecimal columns are visual effects. No shell commands run.

### `NET / IO` · Network throughput

RX is received traffic above the baseline. TX is sent traffic below it. Orbita subtracts consecutive Android byte counters and divides by elapsed time to show device-wide rates in KiB/s or MiB/s. The graph rescales with recent traffic. A tall bar marks a burst of traffic.

### `MKT + NEWS` · Scrolling feeds

The upper strip cycles through quotes and changes. A tilde marks an approximate conversion from USD to EUR using the available EUR/USD rate. The lower strip combines sources and headlines. Open CFG and choose Read news and open sources to follow a story in the browser.

## Earth, radio and hardware

### `NAV / EARTH` · Position and daylight

The rotating globe uses Natural Earth coastlines. The daylight boundary follows UTC and the date. SLEW marks the turn toward your location. LOCKED means the globe has centered on it. GPS, NET and FUSED identify the source of the saved fix. GPS 5/9 means five GPS satellites were used out of nine with a signal near the fix. Dashes mean no matching satellite report was available.

### `WLAN / LINK` · Local Wi-Fi

Read the network name, access point BSSID, primary channel, frequency, signal in dBm and negotiated link rate in Mb/s. With discovery enabled, Android listens for local mDNS services for 14 seconds every five minutes while Orbita is visible and unlocked. HOST counts distinct resolved IP addresses. Silent or isolated devices can be missing. The router may list additional clients.

### `HF / PROPAGATION` · Radio reception paths

Arcs connect reporting stations from WSPR.live. The orange path runs from TX to RX. The labels show callsigns, estimated country codes, frequency, signal-to-noise ratio in dB and distance. TOP ranks nine bands by reports over ten minutes. MAX is the longest sampled path. RX <150 KM counts reports from nearby receivers using a local calculation. Updates run every five minutes. The phone downloads reports over the internet.

### `CELL / RF` · Cellular signal

The panel prefers a registered 5G NR cell, then LTE. PCI identifies the physical cell. BAND and EARFCN or NR-ARFCN describe the radio channel. RSRP is received power in dBm. RSRQ and RSSNR or SS-SINR describe quality and interference in dB. The plot keeps 48 distinct power samples. AGE shows seconds since measurement and STALE appears after 45 seconds. Android may limit updates. Devices without a cellular modem skip this channel.

### `SEISMIC / USGS` · Earthquakes

The globe plots up to 64 epicenters from the USGS magnitude 4.5+ feed for the previous 24 hours. Orbita focuses on the strongest event. Read magnitude and depth in kilometers alongside the event map. The feed is checked every five minutes.

### `ISS / 25544` · Space station tracker

Orbita propagates CelesTrak orbital elements locally with SGP4. Green traces the past orbit and orange the predicted path. The panel shows altitude, speed and time to the next pass above 10° elevation within 24 hours. A geometric pass may occur in daylight. Elements refresh every six hours and expire after seven days.

### `HELIO / NOAA` · Space weather

The trace shows estimated planetary Kp over the last five hours. Higher values indicate greater geomagnetic disturbance. Solar wind readings show speed and density when available. Orbita checks NOAA SWPC for Kp every ten minutes and wind every fifteen. The Sun is an illustration.

### `RAINVIEWER / WX` · Precipitation radar

The crosshair is centered on the same location used by weather. The overlay comes from RainViewer radar tiles, checked every ten minutes. Read the frame time before interpreting the echoes. NO ECHO can also reflect limited coverage. NO DATA means a frame is unavailable.

### `SYSTEM / BUS` · Device diagnostics

Check memory and storage use, battery temperature, voltage and current, network rates and uptime since boot. A missing measurement appears as dashes. Battery current depends on the device and its reporting conventions.

## News, markets and events

### `WORLD NEWS` · Headlines

News cards show the publisher, time and headline. Sources include ANSA and NASA. The order and availability depend on the feeds. The English interface preserves article text in the publisher’s language.

### `MARKET / TAPE` · Prices and candlesticks

Follow up to ten Yahoo Finance tickers. Search by ISIN and check the suggested exchange, or enter a ticker directly. Pin a chart or rotate through the list. Each candle covers one trading day across a month. The body spans open to close and the wick spans low to high. Quotes refresh every 15 minutes while visible and can be delayed. The Italy–Germany ten-year spread uses monthly Eurostat yields in basis points.

### `WORLD / GDACS` · Global hazards

A globe plots active GDACS reports with coordinates. The highlighted point belongs to the event being described. Colors indicate the priority assigned to the report. Coverage and timestamps vary. Follow official emergency guidance for decisions.

### `COSMIC / GCN` · Astronomy notices

NASA General Coordinates Network circulars report transient astronomical events and follow-up observations. Match the circular number to its headline and publication time to identify the report. Later circulars may revise an earlier observation.

### `NET / STATUS` · Online services

Check published incident summaries for GitHub, OpenAI and Discord. The time in milliseconds measures the HTTP request to the status service. It includes network and server delay. CISA Known Exploited Vulnerabilities notices appear here as a separate feed.

### `TREND / DATA` · Popular topics

The channel mixes Italian Wikipedia page views, Hacker News points, Hugging Face model trends, arXiv papers, ANSA cinema headlines and Steam Italy rankings. Each label belongs to its own source. A rank and a page-view count measure different things.

### `LOCAL / NEWS` · Regional news and air

ANSA Lazio headlines matching a keyword get priority. This filter runs locally and stays independent of GPS. When weather is enabled, Open-Meteo supplies the European air quality index and PM2.5 and PM10 particle concentrations in micrograms per cubic meter.

### `COUNTDOWN` · Upcoming events

The nearest upcoming events appear first. Sources include Launch Library, ECB meetings, NASA eclipse tables, locally calculated sunrise and sunset, and predicted ISS passes. Optional calendar access adds the time of your next appointment without its title. Launch times and estimates can change.

## Build and attribution

Open [Orbita](Orbita/) in Android Studio with SDK 35. Run `./gradlew assembleDebug` from that directory. The private release signing key is excluded.

Maps use Natural Earth data. Flight reports come from adsb.lol under ODbL 1.0. Weather and place names use Open-Meteo and GeoNames. RainViewer radar is intended for personal, non-commercial use. The project includes the SGP4 license. External feeds may be delayed or unavailable. [SGP4 license](Orbita/SGP4-LICENSE.txt)
