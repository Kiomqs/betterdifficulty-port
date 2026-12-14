# Naturalist 2.0.7 for Minecraft 26.4 (UNOFFICIAL PORT)

**This is an unofficial port.** It was NOT made by the original authors of Naturalist
(crispytwig / Starfish Studios). The original mod: https://github.com/crispytwig/naturalist

- Ported from the official 26.3 source (version 2.0.7), Fabric only.
- Port made with the original author's permission, on the condition that it is clearly labeled as an unofficial port.
- Code is MIT licensed (see `LICENSE`). Assets are the property of their original authors.
- Requires Fabric Loader 0.20.1+ and Fabric API for 26.4.

Changes versus 26.3: sound types are now data-driven (`BlockSoundSets`), dispenser behaviors moved to
data-driven `dispense_behavior` entries (`data/naturalist/dispense_behavior`), client renderer/menu/item-property
registration uses the new vanilla client registries, and the elephant GUI was adapted to the new GUI extraction API.
