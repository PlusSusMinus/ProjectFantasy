# Playing the graphical battle

From the project root in PowerShell, build with JDK 17 and launch the Swing player:

```powershell
.\mvnw.cmd clean verify
java -cp target/classes org.example.presentation.battle.BattleApplicationMain
```

In IntelliJ, run the same main class with the project SDK. The player opens a fresh
Ifrit and Saria encounter against Training Enemy. The console entry point remains
`org.example.Main`. To edit and save artwork bounds, open
`org.example.presentation.mockup.LayoutMockupMain` separately. The player uses
the built-in 1920 × 1080 layout and scales it to fit the window. Custom layout
imports and human-made production art are deferred.

1. Read the active name at the top and the HP, SP and Shielding status by each unit.
   Select an action in the lower panel. Its button shows the cost, its tooltip
   gives the description, and selecting it shows that description beside the panel.
   Unaffordable actions show “Insufficient SP”. Unused slots stay disabled.
2. Click artwork labelled **Valid target**. Check the **Selected target** label
   and choose **Confirm** to act. Shielding requires explicitly selecting Saria.
   **Cancel** or **Escape** clears an unsubmitted choice.
3. Enemy turns execute automatically. The scrollable log shows the domain's action
   results, including damage, healing, rejection, Shielding expiration and each Ignite event in order. The target card shows its remaining Ignite ticks.
4. At victory or defeat, read the outcome and final party HP. **Play again** starts
   a fresh encounter with an empty log. **Exit** or the window close button ends the session.

## Desktop check

- Resize once. Check that targets, all four action slots, descriptions and the log
  remain readable. Initially Pyroclasm should be disabled at 1 SP.
- Choose Sword Swing and Training Enemy. Press Escape, then repeat and confirm.
  The enemy should go from 60 to 38 HP even if Confirm is clicked twice.
- Shield Saria, allow the enemy turn, then use Pyroclasm. Check the log for 30 Arts
  damage and Shielding expiration. Use First Aid, then finish with Sword Swing if Ignite has not already ended the encounter.
- Check victory and final party HP. Play again and verify round 1, full HP, 1 SP,
  an empty log and no target selection. Close the window during play.
