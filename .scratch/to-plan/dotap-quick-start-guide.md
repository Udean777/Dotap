<!-- to-plan:conversation-plan:v1 id=e772dc04-dafa-4d14-8728-0f7906f4f251 -->

# Dotap Quick Start guide

Planned against branch `dev` at `be07375a50be5c4292590ae9f833797f65f6ade5`. An existing local edit in app/build.gradle.kts is outside the planned edits. Run commands from the repository root.

## Product contract

Give someone who just enabled Dotap a short path from seeing the dot to opening the panel, taking a screenshot, moving the dot and changing one shortcut. Offer the same guide permanently from Home. A returning user should be able to answer “what does my double tap do now?” from the first screenful of instructions. Deliver English and Indonesian together. Interactive practice is a separate feature.

## Approach and decisions

Use one scrollable native Compose screen, with the title “How to use Dotap”, a Back control and a link to Gesture Settings. Reading a shortcut description never executes it. Keep the guide in the existing presentation/onboarding package to preserve the package layout. Use existing icons, typography and strings where their meanings match.

Show the guide automatically once to new users who agree to setup and connect the service. Users who choose Not now, and existing users updating the app, can open it from Home. Users returning from Android settings with the service still disabled see Home and its existing status/help controls. A pending introduction survives a process restart. Opening the guide manually also satisfies the pending introduction.

## Implementation slices

### T1. Build the guide and make it reachable from Home

**Depends on** none.

- Add GuideUiState, GuideUiEvent, GuideUiEffect, GuideViewModel, GuideRoute and a stateless GuideScreen with previews. Wire the factory in di/AppContainer and presentation/navigation/ScreenViewModelFactories. Register GUIDE in Destinations and DotapNavHost. Add “How to use Dotap” to HomeScreen with a HomeUiEvent and HomeUiEffect. Back returns to Home. “Change gestures” opens the existing Gestures destination and Back returns to the guide.
- Use SettingsRepository.settings and ObserveServiceStatusUseCase. Collect real values before drawing personalized instructions. Reuse presentation/common/ActionLabel and existing gesture labels. Keep resource resolution in Compose and inject dispatchers into the ViewModel. Use the same effective gesture mappings as the overlay.
- Section 1 explains how to find the dot. For a connected service with a visible dot, invite the user to find it along the screen edge. If the dot is hidden, point to the Home visibility toggle. If the service is disabled or disconnected, direct the reader back to Home for the existing setup or troubleshooting flow.
- Section 2 shows single tap and double tap with their current assignments. With defaults, explain opening the panel and briefly hiding the dot during a screenshot. Tie each hint to its assigned action. Respect the app's current Android-version restriction on screenshots. Show long press and the four directional gestures in a compact expandable list, including unassigned values. For Launch App, reuse existing app-label lookup and show a localized fallback for a missing target.
- Section 3 explains dragging. Describe edge snapping only while enabled. Section 4 offers a concrete customization example, such as assigning Flashlight to long press, with a button to Gesture Settings. Returning reflects any edits immediately.
- Add strings to values/strings.xml and values-in/strings.xml. Use heading semantics, descriptive controls, ordinary vertical scrolling and text that wraps at large font sizes.
- Verify with GuideViewModelTest and HomeViewModelTest using fakes, runTest and Turbine. Exercise defaults, reassignment while open, unassigned gestures, missing app, snap off, all service states, hidden dot, and navigation events. Run `./gradlew testDebugUnitTest --tests '*GuideViewModelTest' --tests '*HomeViewModelTest' assembleDebug`. On device, follow Home → guide → Gesture Settings → guide → Home and verify the new assignment appears.

### T2. Present the guide once after successful setup

**Depends on** T1 and its working destination.

- Add a pending-guide Boolean to DotSettings, Defaults, SettingsKeys and SettingsMapper. A missing key reads false. In OnboardingViewModel, Agree writes onboarding completion and pending=true in the same SettingsRepository.update. Not now completes onboarding with pending=false. Both currently mark onboarding complete, so completion alone cannot distinguish the two paths.
- Preserve the disclosure and the existing OnboardingRoute handoff to system settings and Home. At the resumed Home destination, open the guide when persisted pending state and observed ENABLED_CONNECTED status are both true. Observe eligibility as lifecycle-aware state, checking the current destination before single-top navigation. Mark pending false when GuideRoute is displayed. Clearing on arrival permits recovery if Android kills the process before navigation. Never clear it merely because system settings opened.
- Add tests in DotSettingsTest, SettingsMapperTest, DataStoreSettingsRepositoryTest, OnboardingViewModelTest and Home/Guide ViewModel tests. Verify missing-key upgrade, persistence across reopening, Agree versus Not now, disconnected → connected, guide arrival and repeated connection after dismissal. Verify manual entry clears a pending introduction.
- Run `./gradlew testDebugUnitTest`. On a physical device, accept, enable, return and observe exactly one guide. Back and relaunch should show Home. Repeat with rotation and with process recreation while Android settings is foregrounded. Separately exercise Not now, backing out without enabling, and later enabling. Record the device and Android version.

### T3. Verify the reading experience and record delivery

**Depends on** T1 and T2. Integrate sequentially because both slices touch navigation, Home and guide state.

- Test a clean install with default settings on a supported physical device. Follow the displayed instructions to open the panel, take a screenshot, drag the dot and remap a gesture. Inspect the saved screenshot for the absence of the dot. Reopen the guide and compare its text with the gesture's actual behavior.
- Repeat the guide in Indonesian, dark mode, large font and TalkBack. Verify meaningful reading order, expanded gesture rows, reachable controls and no clipped copy. Test that reading and scrolling never trigger mapped actions. Check an upgrade with pre-existing custom assignments opens Home and preserves them.
- Add the guide requirement beside onboarding/settings in docs/PRD.md and focused milestone/checklist entries in docs/ROADMAP.md. Mark completion against observed results. Record any untested device cases explicitly.
- Run `./gradlew spotlessApply testDebugUnitTest lintDebug detekt` followed by `./gradlew spotlessCheck assembleDebug`. Expect clean checks and an installable APK.

## Acceptance coverage

| Outcome | Evidence |
| --- | --- |
| A first-time user can find, try, move and customize the dot | T1 four sections and T3 physical walkthrough |
| Setup offers the guide once and Home always offers it | T2 persistence, lifecycle and upgrade checks |
| Instructions match the actual configuration after editing | T1 state tests and guide → Gestures → guide walkthrough |
| English and Indonesian work with assistive settings | T3 bilingual large-font and TalkBack checks |

## Guardrails

Keep all guide data local. Reuse the existing disclosure, settings and status interfaces. This feature requires no new dependency, permission, accessibility capability or overlay changes. Resolve routine implementation or fixture corrections within this scope. Revisit the plan if a change requires expanding service access or altering consent behavior.
