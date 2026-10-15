# Platypus Android

Jetpack Compose visual prototype of the supplied iOS profile/settings screens.
Uses iOS-like grouped forms, blue actions, green switches, and light/dark themes.

## Prototype

- Add, activate, rename, delete, undo deletion, and cycle through profiles.
- Edit default detection settings and enable independent settings for all nine locations.
- Configure Person, Car, Cyclist, Bicycle, and Bench with conditional sound,
  volume, speech options, haptics, intensity, and grouped feedback controls.
- English and German follow the device language.
- TalkBack support includes named switches, heading navigation, percentage sliders,
  profile-change live announcements, and custom profile actions.

All changes are in memory (retained across rotation, reset on app process restart).
There is no camera, detection, audio playback, vibration engine, or backend.
Android TalkBack is the equivalent of iOS VoiceOver; VoiceOver itself is not
available on Android. A manual TalkBack pass is recommended on a physical device,
especially after revealing/hiding options and using the sound menu.
