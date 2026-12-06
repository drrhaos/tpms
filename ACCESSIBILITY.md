# Accessibility

TPMS Monitor is used while driving, often by people who are not technical and not young. Our aim is that anyone can set it up, read the tyre state at a glance and understand an alert without reading small print.

## What we do

- **Readable at a glance.** The four pressure readings on the main screen are as large as the screen allows and sit in the corners next to their wheels. Colour appears only for a deviation; a normal reading stays neutral.
- **Never colour alone.** Every alert has words as well as a colour: the wheel's name and the problem ("Low pressure" / «Низкое давление»), and the window's title names the severity ("TYRE FAULT" in red, "Attention" in yellow).
- **More than one sense.** A dangerous state is shown as a red window over any app, sounded as an alarm signal repeated until acknowledged, and posted as a notification. Warnings show a yellow banner with a short signal.
- **Plain language.** Settings and setup steps avoid technical terms and spell out menu paths («Настройки → Приложения → TPMS Monitor → …»). Steps that cannot be checked by the app are numbered and ticked by hand.
- **Two languages.** English and Russian, following the system language or chosen in Settings.
- **Light and dark.** Appearance follows the system or can be set to light or dark; alert windows are always dark for contrast at night.
- **Screen readers.** Widgets describe the readings for TalkBack; buttons and switches have labels.

## Supported environments

- Android 9 (API 28) and newer, on car head units and phones/tablets.
- Landscape head unit screens from 1024×600 to 1920×720, portrait head unit screens and phones.
- TalkBack and the system font size on standard Android; head unit firmwares may lack these settings.

## Known limitations

- **Font size on the main screen.** The pressure readings are sized to fill the screen and do not grow with the system font size (they are already as large as fits). Text in Settings, onboarding and notifications does follow it.
- **TalkBack on the main screen.** A wheel reading is announced by the wheel's name only, without its pressure and temperature.
- **Small touch targets.** The double-arrow buttons for swapping wheels on the Sensors screen are 36 dp, below the recommended 48 dp.
- **Sound depends on the head unit.** Some head units route the alarm stream nowhere; the alert sound can be moved to the navigation or media stream in Settings → Alert signal → "Can't hear the signal?".
- **Not yet tested** with Switch Access, external keyboards or by screen reader users on real head units.

## Report a barrier

If something is hard to see, hear, read or operate, please open an issue with the *Accessibility barrier* form and describe what you tried, on which device, and what got in the way. Barriers that affect understanding an alert are treated as bugs with high priority.
