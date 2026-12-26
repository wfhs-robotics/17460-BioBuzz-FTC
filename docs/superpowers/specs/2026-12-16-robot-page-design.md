# Robot page: design

**Why:** tune the shooter, hood and autos from a laptop without re-uploading code, and see all telemetry in one place. For practice and the pit.

**Decided:** settings only. The page has no buttons that run the shooter, gate or intake. It can pick, start and stop OpModes.

## Approach
- **Picked:** our own page on top of FTC Dashboard's existing connection (web socket on port 8000).
- **Stock dashboard only:** no work, but not laid out for our robot. Still there at `/dash` as a backup.
- **Own server too:** full control, but a lot of networking code to maintain for no gain.

## Parts
- `core/Settings.kt`: one `@Config` object per group. Every changeable number lives here.
- `utils/Panel.kt`: sends each `telemetry` line to both the Driver Station and the page.
- `assets/dash/robot.html`: the page. One file, no internet needed. Served at `http://192.168.43.1:8080/dash/robot.html`.

## Rules
- Nothing is sent until Apply is pressed. Blank, non-number or out-of-range values are refused, and nothing in that batch is sent.
- The robot also limits servo positions to 0..1, powers to 0..1 and RPM to 0..6000.
- Values last until the Robot Controller app restarts. Copy Settings.kt gives a full file to replace `Settings.kt` with.
- If the connection drops, the page says so, greys out old data and reconnects by itself.
- Shooter values act right away. Gate, unloader, hood and feeding act on the next button press. Auto values are read at INIT.

## Checks
Run the page against a stand-in robot built from the real FTC Dashboard classes and our real `Settings.kt`: values arrive, bad values are refused, unsaved edits survive robot updates, and it reconnects.
