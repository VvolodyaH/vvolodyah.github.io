# Orbita 83 · v6.23

An Android launcher and live wallpaper with a rotating Earth, local weather and a scrolling terminal. Tap the background to switch between up to 23 channels without leaving your home screen.

[**GitHub project**](https://github.com/VvolodyaH/orbita-83) · [**Download APK**](https://raw.githubusercontent.com/VvolodyaH/vvolodyah.github.io/main/orbita-83/Orbita83_6.23.apk) · [6.23 build notes](https://github.com/VvolodyaH/orbita-83/tree/main/releases/6.23) · [Website](https://vvolodyah.github.io/orbita-83/) · [SHA-256](SHA256SUMS.txt)

New in 6.23 • Follow one public X account in a text-only channel and see its latest recent post in the NEWS ticker. No account is preselected.

## English edition

<a href="screenshots/earth.png"><img width="190" src="screenshots/earth.png" alt="Home"></a> <a href="screenshots/flex.png"><img width="190" src="screenshots/flex.png" alt="Flex preview"></a> <a href="screenshots/apps.png"><img width="190" src="screenshots/apps.png" alt="App drawer"></a> <a href="screenshots/cfg.png"><img width="190" src="screenshots/cfg.png" alt="Settings"></a>

Captured in English on an offline Android emulator. A CITY label marks the fallback location. Flex appears inside its phone preview. Live readings depend on the device, permissions and network.

## X / Social Feed

In CFG, choose X / Choose account and save one public handle, with or without @. The account field starts blank. Until you set it, automatic rotation skips this channel and no X feed is requested. The channel displays up to 40 recent text posts and cycles every nine seconds, splitting long posts across screens. Open a source from CFG / X. The NEWS ticker includes the newest post for 24 hours after publication, shortened to 180 characters if needed. Other headlines and market prices remain available.

With online channel data enabled, the device sends the handle to nitter.mizuki.st and nitter.netbub.com over HTTPS approximately every 40 minutes while Orbita is visible. The unofficial feeds can lag, miss posts or stop working. A failed refresh keeps the local cache and retries after ten minutes. Deep Sleep pauses requests while asleep. Change or clear the account to erase its cached posts. No X login or AI is required.

## MOTHER / Onboard AI

REACTIVE handles 36 conditions without a model. INTELLIGENCE uses local Qwen3 to select and combine measured trends and choose a delivery window. Automatic analysis runs between 05:00 and 06:00 local time on external power, subject to Android scheduling. Generate now also works on battery. Messages are in English. Turn off MOTHER to erase its 30-day summaries. No calendar data or extra GPS requests are used. On a new installation all channel switches are enabled, including PUBLIC IP (ipwho.is). Device support and permissions still apply. The first launch on ARM64 offers an optional 1.11 GB Qwen3 download from Hugging Face, shared with WAR ROOM. Choose Later to defer it to CFG / AI CORE.

## WAR ROOM / Global Conflicts

Open CFG, enable WAR ROOM and select **AI CORE** to download Qwen3 1.7B (1.11 GB, ARM64 only). The optional channel reads eight English feeds, analyzes headlines and excerpts locally and shows reported attackers, targets and approximate locations. An orange arc indicates a reported connection. It does not show a measured trajectory. Yellow marks a location with no mapped attacker. The model can make mistakes. [Controls, data sources and limitations](https://github.com/VvolodyaH/orbita-83/tree/main/releases/6.19)

## Public IP / GEO

PUBLIC IP / GEO shows the IPv4 or IPv6 address used for the lookup. The globe estimates the network exit location, which can differ from your GPS position. A VPN or mobile gateway may place it far away. The lookup provider sees the public IP. Orbita sends no GPS coordinates or device IDs for this feature. [Example with test data](screenshots/modules/public-ip.png) · [IPWhois](https://ipwhois.io/documentation)

## Quick start

### Choose a display

Install the APK on Android 8 or later. Open Orbita 83 and select it as your default Home app, or choose Orbita in Android’s live wallpaper picker to keep your current launcher. Italian as the primary system language enables Italian settings. Other languages use English. From 6.7 onward, Orbita checks the published version on GitHub Pages once a day while Home, Flex or settings are active. A newer build shows UPDATE in the header. Open CFG and tap the version button to visit the download page or check again. Installation always requires your action.

### Launch an app

Swipe up on Home or Flex. Tap CFG for settings. Hold the background to pause channel rotation and release to resume. Tap a + in Favorites to add a favorite. Search by name or sort the remaining apps by name, install date or USE. USE counts launches from Orbita on this device. Hold an icon in Other Apps for app info or uninstall options.

### Tune the console

Open CFG to select the starting channel and turn individual feeds on or off. Enable precise location for local readings. Weather and aircraft queries may send location information to their providers. Hide sensitive channels before sharing screenshots.

### Set up Flex · beta

On supported Galaxy Z Flip devices, add Orbita Flex to the Launcher widget in Good Lock’s MultiStar. Open the cover display settings in Orbita to enable automatic return. This optional mode uses overlay and usage access to detect the active launcher. One UI controls Home, the lock screen and Always On Display. Behavior varies by firmware.

## Module guide

The 24 panel screenshots below use the Orbita 83 v6.6 renderer on Android with sample readings, archived data and illustrative headlines. They show how to read each display. Select a screenshot to see it at full resolution.

## Always on the dashboard

### `RTC:00` · Device clock

<a href="screenshots/modules/clock.png"><img width="340" alt="Device clock — Orbita 83 sample display" src="screenshots/modules/clock.png"></a>

The large digits show local hours and minutes. The orange pair counts seconds. The line below shows the weekday and date. The clock uses the phone’s time zone. Samsung’s Always On Display has its own clock settings.

### `DC BUS` · Battery

<a href="screenshots/modules/battery.png"><img width="340" alt="Battery — Orbita 83 sample display" src="screenshots/modules/battery.png"></a>

The percentage and segmented bar show the charge reported by Android. CHARGE means external power is charging the battery. BATT means the device is running on its battery. The bar changes color at low charge.

### `AIR / 100 KM` · Aircraft reports

<a href="screenshots/modules/aircraft.png"><img width="340" alt="Aircraft reports — Orbita 83 sample display" src="screenshots/modules/aircraft.png"></a>

The compact display omits the aircraft radar and skips its requests. The center is your last accepted position or the fallback city. The edge is 100 km away. A short tail shows the direction a flight came from. The orange contact gives its callsign or hex ID, barometric altitude in meters when available, ground speed in km/h, horizontal distance and the age of the position in seconds. MAG follows magnetic north and TRUE keeps geographic north at the top. Orbita checks adsb.lol every 45 seconds while visible, subject to daily and provider limits. The sweep is decorative. NO ECHO means no qualifying reports. STALE means the data has expired.

### `WX / DATA` · Local weather and light

<a href="screenshots/modules/weather.png"><img width="340" alt="Local weather and light — Orbita 83 sample display" src="screenshots/modules/weather.png"></a>

Open-Meteo supplies temperature in °C, conditions, wind speed in km/h and relative humidity (RH). LIGHT is the phone’s ambient light sensor in lux, so it can change when you walk indoors. The time marks the weather update. CITY identifies the fallback location. Long names scroll across the panel.

### `SYSLOG > TTY01` · Terminal log

<a href="screenshots/modules/terminal.png"><img width="620" alt="Terminal log — Orbita 83 sample display" src="screenshots/modules/terminal.png"></a>

The command loop prints readings from the current channel, weather, aircraft, power and available sensors. Magnetic field strength is in microteslas and pressure in hPa. STEPS COUNTER shows the total since local midnight when enabled. The typing effect and hexadecimal columns are visual effects. No shell commands run. After the first WLAN check, an orange WLAN + line identifies an address absent from the previous check on that network. It stays for a minute. A changed IP can trigger the same notice. Orbita keeps no offline device history.

### `NET / IO` · Network throughput

<a href="screenshots/modules/traffic.png"><img width="620" alt="Network throughput — Orbita 83 sample display" src="screenshots/modules/traffic.png"></a>

RX is received traffic above the baseline. TX is sent traffic below it. Orbita subtracts consecutive Android byte counters and divides by elapsed time to show device-wide rates in KiB/s or MiB/s. The graph rescales with recent traffic. A tall bar marks a burst of traffic.

### `MKT + NEWS` · Scrolling feeds

<a href="screenshots/modules/ticker.png"><img width="620" alt="Scrolling feeds — Orbita 83 sample display" src="screenshots/modules/ticker.png"></a>

The upper strip cycles through quotes and changes. A tilde marks an approximate conversion from USD to EUR using the available EUR/USD rate. The lower strip combines sources and headlines. Open CFG and choose Read news and open sources to follow a story in the browser.

## Earth, radio and hardware

### `NAV / EARTH` · Position and daylight

<a href="screenshots/modules/earth.png"><img width="620" alt="Position and daylight — Orbita 83 sample display" src="screenshots/modules/earth.png"></a>

The rotating globe uses Natural Earth coastlines. The daylight boundary follows UTC and the date. SLEW marks the turn toward your location. LOCKED means the globe has centered on it. GPS, NET and FUSED identify the source of the saved fix. GPS 5/9 means five GPS satellites were used out of nine with a signal near the fix. Dashes mean no matching satellite report was available.

### `WLAN / LINK` · Local Wi-Fi

<a href="screenshots/modules/wifi.png"><img width="620" alt="Local Wi-Fi — Orbita 83 sample display" src="screenshots/modules/wifi.png"></a>

Only WLAN reads Wi-Fi link details. Automatic device discovery runs independently when enabled. Read the network name, access point BSSID, primary channel, frequency, signal in dBm and negotiated link rate in Mb/s. Each 14-second check combines the device’s Wi-Fi address and default gateway with mDNS and SSDP replies. On private IPv4 Wi-Fi networks from /24 to /30, Orbita also sends up to two ICMP echo requests per address. Reverse DNS can identify devices that respond. HOST counts distinct addresses from the latest check. The panel favors advertised friendly names, then service or model names. Checks run every five minutes while Orbita is visible and unlocked. Silent devices and isolated clients may be missing. One device can use more than one address.

### `HF / PROPAGATION` · Radio reception paths

<a href="screenshots/modules/propagation.png"><img width="620" alt="Radio reception paths — Orbita 83 sample display" src="screenshots/modules/propagation.png"></a>

Arcs connect reporting stations from WSPR.live. The orange path runs from TX to RX. The labels show callsigns, estimated country codes, frequency, signal-to-noise ratio in dB and distance. TOP ranks nine bands by reports over ten minutes. MAX is the longest sampled path. RX <150 KM counts reports from nearby receivers using a local calculation. Updates run every five minutes. The phone downloads reports over the internet.

### `CELL / RF` · Cellular signal

<a href="screenshots/modules/cellular.png"><img width="620" alt="Cellular signal — Orbita 83 sample display" src="screenshots/modules/cellular.png"></a>

CELL samples the modem only while displayed. A change alert compares the latest reading with the previous sample. Changes between visits may go unseen. The panel prefers a registered 5G NR cell, then LTE. PCI identifies the physical cell. BAND and EARFCN or NR-ARFCN describe the radio channel. RSRP is received power in dBm. RSRQ and RSSNR or SS-SINR describe quality and interference in dB. The plot keeps 48 distinct power samples. AGE shows seconds since measurement and STALE appears after 45 seconds. Android may limit updates. Devices without a cellular modem skip this channel.

### `SEISMIC / USGS` · Earthquakes

<a href="screenshots/modules/seismic.png"><img width="620" alt="Earthquakes — Orbita 83 sample display" src="screenshots/modules/seismic.png"></a>

The globe plots up to 64 epicenters from the USGS magnitude 4.5+ feed for the previous 24 hours. Orbita focuses on the strongest event. Read magnitude and depth in kilometers alongside the event map. The feed is checked every five minutes.

### `ISS / 25544` · Space station tracker

<a href="screenshots/modules/iss.png"><img width="620" alt="Space station tracker — Orbita 83 sample display" src="screenshots/modules/iss.png"></a>

Orbita propagates CelesTrak orbital elements locally with SGP4. Green traces the past orbit and orange the predicted path. The panel shows altitude, speed and time to the next pass above 10° elevation within 24 hours. A geometric pass may occur in daylight. Elements refresh every six hours and expire after seven days.

### `HELIO / NOAA` · Space weather

<a href="screenshots/modules/solar.png"><img width="620" alt="Space weather — Orbita 83 sample display" src="screenshots/modules/solar.png"></a>

The trace shows estimated planetary Kp over the last five hours. Higher values indicate greater geomagnetic disturbance. Solar wind readings show speed and density when available. Orbita checks NOAA SWPC for Kp every ten minutes and wind every fifteen. The Sun is an illustration.

### `RAINVIEWER / WX` · Precipitation radar

<a href="screenshots/modules/radar.png"><img width="620" alt="Precipitation radar — Orbita 83 sample display" src="screenshots/modules/radar.png"></a>

The crosshair is centered on the same location used by weather. The overlay comes from RainViewer radar tiles, checked every ten minutes. Read the frame time before interpreting the echoes. NO ECHO can also reflect limited coverage. NO DATA means a frame is unavailable.

### `SYSTEM / BUS` · Device diagnostics

<a href="screenshots/modules/system.png"><img width="620" alt="Device diagnostics — Orbita 83 sample display" src="screenshots/modules/system.png"></a>

Check memory and storage use, battery temperature, voltage and current, network rates and uptime since boot. A missing measurement appears as dashes. Battery current depends on the device and its reporting conventions.

## News, markets and events

### `WORLD NEWS` · Headlines

<a href="screenshots/modules/news.png"><img width="620" alt="Headlines — Orbita 83 sample display" src="screenshots/modules/news.png"></a>

News cards show the publisher, time and headline. Sources include ANSA and NASA. The order and availability depend on the feeds. The English interface preserves article text in the publisher’s language.

### `MARKET / TAPE` · Prices and candlesticks

<a href="screenshots/modules/market.png"><img width="620" alt="Prices and candlesticks — Orbita 83 sample display" src="screenshots/modules/market.png"></a>

Follow up to ten Yahoo Finance tickers. Search by ISIN and check the suggested exchange, or enter a ticker directly. Pin a chart or rotate through the list. Each candle covers one trading day across a month. The body spans open to close and the wick spans low to high. Quotes refresh every 15 minutes while visible and can be delayed. The Italy–Germany ten-year spread uses monthly Eurostat yields in basis points.

### `WORLD / GDACS` · Global hazards

<a href="screenshots/modules/hazards.png"><img width="620" alt="Global hazards — Orbita 83 sample display" src="screenshots/modules/hazards.png"></a>

A globe plots active GDACS reports with coordinates. The highlighted point belongs to the event being described. Colors indicate the priority assigned to the report. Coverage and timestamps vary. Follow official emergency guidance for decisions.

### `COSMIC / GCN` · Astronomy notices

<a href="screenshots/modules/cosmic.png"><img width="620" alt="Astronomy notices — Orbita 83 sample display" src="screenshots/modules/cosmic.png"></a>

NASA General Coordinates Network circulars report transient astronomical events and follow-up observations. Match the circular number to its headline and publication time to identify the report. Later circulars may revise an earlier observation.

### `NET / STATUS` · Online services

<a href="screenshots/modules/status.png"><img width="620" alt="Online services — Orbita 83 sample display" src="screenshots/modules/status.png"></a>

Check published incident summaries for GitHub, OpenAI and Discord. The time in milliseconds measures the HTTP request to the status service. It includes network and server delay. CISA Known Exploited Vulnerabilities notices appear here as a separate feed.

### `TREND / DATA` · Popular topics

<a href="screenshots/modules/trends.png"><img width="620" alt="Popular topics — Orbita 83 sample display" src="screenshots/modules/trends.png"></a>

The channel mixes Italian Wikipedia page views, Hacker News points, Hugging Face model trends, arXiv papers, ANSA cinema headlines and Steam Italy rankings. Each label belongs to its own source. A rank and a page-view count measure different things.

### `LOCAL / NEWS` · Regional news and air

<a href="screenshots/modules/local.png"><img width="620" alt="Regional news and air — Orbita 83 sample display" src="screenshots/modules/local.png"></a>

ANSA Lazio headlines matching a keyword get priority. This filter runs locally and stays independent of GPS. When weather is enabled, Open-Meteo supplies the European air quality index and PM2.5 and PM10 particle concentrations in micrograms per cubic meter.

### `COUNTDOWN` · Upcoming events

<a href="screenshots/modules/countdown.png"><img width="620" alt="Upcoming events — Orbita 83 sample display" src="screenshots/modules/countdown.png"></a>

The nearest upcoming events appear first. Sources include Launch Library, ECB meetings, NASA eclipse tables, locally calculated sunrise and sunset, and predicted ISS passes. Optional calendar access adds the time of your next appointment without its title. Launch times and estimates can change.

## Build and attribution

For the 6.7 source project, open the [Orbita 83 repository](https://github.com/VvolodyaH/orbita-83) in Android Studio with SDK 35. Run `./gradlew assembleDebug` from that directory. The private release signing key is excluded.

Maps use Natural Earth data. Flight reports come from adsb.lol under ODbL 1.0. Weather and place names use Open-Meteo and GeoNames. RainViewer radar is intended for personal, non-commercial use. The project includes the SGP4 license. External feeds may be delayed or unavailable. [SGP4 license](https://github.com/VvolodyaH/orbita-83/blob/main/SGP4-LICENSE.txt)
