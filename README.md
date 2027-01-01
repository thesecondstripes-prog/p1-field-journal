# P1 Field Journal

Pin one quest in a RuneLite sidebar and watch its status change. A red shield opens the journal. All tracking is local to your current session.

## Using the journal

1. Install **P1 Field Journal** and open the shield in the sidebar. The panel starts idle.
2. Choose a quest and select **Track**. The journal waits for two consecutive game ticks with the same reading.
3. Select **Pause** to clear the readings. Selecting a different quest also clears them. Select **Track** to begin again.

The journal stops tracking when it confirms a completed quest. Loading screens, logout, world changes and a change of local player end the observation. Three consecutive unavailable readings also stop tracking.

### Rune Mysteries

For this quest the journal also shows the stage and counts air talismans in your inventory. Start tracking before beginning the quest. Wait for the starting state to be recorded.

| Reading | Quest state | Stage | Air talismans |
| --- | --- | ---: | ---: |
| Starting state | Not started | 0 | 0 |
| Quest start | In progress | 1 | 1 |

Both rows must hold for two consecutive ticks each, in order. A conflicting reading or missing inventory clears the starting evidence. After observing the change, the journal leaves the result on screen and stops tracking. It cannot tell how you obtained an item or reconstruct a missed start.

## Privacy and scope

The plugin uses RuneLite's quest list and quest status. For Rune Mysteries it reads the quest varp and the count of one item. It compares the local player object only to detect a session change. It reads no player names or chat, saves no history and sends no data. It provides no game inputs, sign-in, overlays, dialogue instructions or movement.

## Development

Use JDK 21 and Gradle 8.14.3. Run `gradle build` to compile against RuneLite 1.13.10 with Java 11 compatibility and run the offline journal checks. The Plugin Hub uses its standard build and selects the client version. The checks exercise synthetic state transitions and sidebar creation. They do not establish live quest progression.

The landscape and crest are drawn with Java2D. The repository contains no external image files, route tables or dialogue text.

Licensed under the BSD 2-Clause License. See [LICENSE](LICENSE).
