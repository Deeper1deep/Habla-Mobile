HABLA — Complete Premium UI/UX & Brand Identity Redesign

Project

Repository: https://github.com/Deeper1deep/Habla-Mobile

You are a senior Android product designer, brand identity designer, and Kotlin Jetpack Compose engineer.

Your task is to transform Habla into a polished, premium-quality Spanish learning application while preserving its educational purpose, existing architecture, offline-first behavior, and all working functionality.

This is a complete visual identity and application UI redesign, not a superficial theme change.

1. Understand Before Implementation

Before changing anything:

1. Read README.md.
2. Read docs/PRODUCT_BRIEF.md completely.
3. Read DECISIONS.md.
4. Read AI_SOFTWARE_DEVELOPMENT_STANDARD_EN.md completely.
5. Inspect the entire Android application source code.
6. Inspect every existing screen, component, navigation route, theme, and resource.
7. Identify the current implemented features versus planned features.
8. Run baseline tests and build checks.
9. Document the existing functionality that must be preserved.

Do not assume that a feature described in the product brief is already implemented.

Do not fabricate learning content, audio recordings, progress statistics, or completed functionality.

2. Brand Identity

Brand name: Habla

Tagline:
"Learn Spanish. Speak Confidently."

Brand personality:

- Premium.
- Friendly.
- Intelligent.
- Calm.
- Modern.
- Educational.
- Trustworthy.

The identity should feel like a professionally designed language-learning product, not a children's game.

Primary logo

Create an original vector-based logo.

Concept:

- An elegant open book.
- A subtle speech or language-inspired symbol integrated into the book.
- A small terracotta accent representing communication and discovery.
- Clean, recognizable geometry.
- Excellent visibility at small sizes.

Deliver:

- Primary logo.
- Horizontal logo.
- Compact symbol.
- Monochrome logo.
- Light-background logo.
- Dark-background logo.

Use SVG or Android-compatible vector assets where appropriate.

Application icon

Design a professional Android adaptive launcher icon.

Requirements:

- Recognizable at small sizes.
- Simple and distinctive silhouette.
- Forest-green background.
- Warm ivory book symbol.
- Small terracotta accent.
- No tiny text.
- No unnecessary gradients or decorative clutter.
- Correct foreground/background adaptive icon layers.
- Verify Android launcher rendering and masking.

Generate all required Android mipmap resources.

3. Design System

Use the following visual direction:

Primary palette:

- Forest Green: #073F32
- Deep Green: #0B3028
- Warm Cream: #F7F1E6
- Terracotta: #E77C48
- Soft Mint: #A8D6BD
- White: #FFFFFF

Create semantic color tokens for:

- Background.
- Surface.
- Elevated surface.
- Primary text.
- Secondary text.
- Primary action.
- Secondary action.
- Success.
- Error.
- Warning.
- Disabled states.
- Dividers.

Implement complete light and dark themes.

Dark mode must be carefully designed, not simply created by inverting colors.

Typography

Use a professional Arabic and Latin typography combination.

Requirements:

- Arabic UI: natural, highly readable Arabic font.
- Spanish UI: clean Latin font.
- Proper Arabic shaping.
- Correct RTL and LTR behavior.
- Consistent font weights.
- Clear hierarchy between titles, descriptions, labels, and learning content.

Use licensed, locally bundled fonts when appropriate and verify APK size impact.

Spacing and components

Follow an 8dp-based spacing system.

Use:

- Consistent rounded corners.
- Subtle elevation.
- Carefully controlled shadows.
- Consistent iconography.
- Comfortable touch targets.
- Clean card layouts.
- Smooth but restrained transitions.

Avoid excessive glassmorphism, excessive gradients, and unnecessary animations.

4. Complete Application Redesign

Redesign every existing screen, not only the home screen.

A. Home / Today

The first screen must immediately communicate:

- Greeting in natural Egyptian Arabic.
- Current CEFR learning level.
- Today's learning session.
- Estimated duration: 10 minutes.
- Daily lesson progress.
- Due vocabulary reviews.
- Primary Start Learning action.
- Weekly learning overview, using real stored data.

Make the primary learning action visually prominent.

The screen should feel motivating without guilt, artificial urgency, or streak pressure.

B. Lesson Experience

Create an immersive learning interface.

Include where supported by the existing lesson engine:

- Lesson title.
- Lesson progress.
- Spanish vocabulary.
- Audio playback.
- Egyptian Arabic meaning.
- Pronunciation support.
- Contextual examples.
- Grammar explanations.
- Exercise instructions.
- Answer feedback.
- Retry functionality.
- Session completion.

Spanish must remain visually distinct from Arabic explanations.

C. Vocabulary Learning

Create an elegant vocabulary interface.

Each vocabulary card should support:

- Spanish expression.
- Arabic meaning.
- Audio playback.
- Example sentence.
- Learning status.
- Review scheduling information where appropriate.

Use clear visual distinctions between new, learning, and established vocabulary.

D. Review Experience

Make spaced repetition feel simple and understandable.

Display:

- Due review count.
- Review progress.
- Vocabulary recall exercises.
- Appropriate difficulty feedback.
- Completion summary.

Never expose complicated SM-2 calculations to the learner.

E. Progress

Build a professional learning progress dashboard.

Show only metrics supported by actual stored learning data.

Potential visualizations:

- Completed lessons.
- Vocabulary learning states.
- Review accuracy.
- Listening practice.
- Weekly activity.
- Demonstrated learning progress.

Do not confuse lesson completion with actual CEFR proficiency.

F. Settings

Create a clean settings interface.

Organize existing settings into clear sections:

- Appearance.
- Audio.
- Learning preferences.
- Daily learning preferences.
- Data and backup, only where implemented.
- About Habla.

Do not display nonfunctional settings.

5. Navigation

Inspect existing navigation before making changes.

Create a consistent, intuitive navigation structure.

Potential destinations:

- Today.
- Learn.
- Vocabulary.
- Progress.
- Settings.

Use an elegant bottom navigation bar where appropriate.

Avoid unnecessary navigation destinations and duplicated features.

All navigation elements must work.

6. Motion and Interaction

Use professional micro-interactions:

- Smooth screen transitions.
- Subtle button feedback.
- Animated progress indicators.
- Audio playback states.
- Correct and incorrect answer feedback.
- Small completion animations.

Animations must be fast, purposeful, and lightweight.

Respect Android accessibility settings and reduced-animation preferences.

Do not introduce unnecessary battery or memory consumption.

7. Offline-First Requirements

This is a critical product requirement.

Preserve:

- Local database architecture.
- Room persistence.
- DataStore preferences.
- Offline lesson access.
- Local audio architecture.
- Existing review scheduling.
- Existing learning progress.

Do not add:

- Mandatory internet access.
- Backend dependencies.
- Accounts.
- Advertising.
- Analytics.
- Paid APIs.

The redesigned UI must work completely offline.

8. Technical Implementation

Technology:

- Kotlin.
- Jetpack Compose.
- Material 3 where appropriate.
- Existing Room and DataStore architecture.

Implementation rules:

1. Build reusable Compose components.
2. Centralize design tokens.
3. Avoid duplicated styling.
4. Keep business logic outside UI components.
5. Preserve ViewModel and repository responsibilities.
6. Use existing navigation architecture where suitable.
7. Preserve database compatibility.
8. Avoid unnecessary dependencies.
9. Keep UI state predictable.
10. Handle loading, empty, error, success, and disabled states.

Do not replace the application architecture just to achieve a visual redesign.

9. Required Brand Deliverables

Create and integrate:

- Complete Habla logo system.
- Android adaptive launcher icon.
- Splash screen branding.
- Light theme.
- Dark theme.
- Typography system.
- Color system.
- Reusable UI components.
- Updated application screens.
- Updated illustrations and learning visuals where needed.

All assets must be integrated into the actual Android project.

10. Quality Assurance

After implementation:

- Run unit tests.
- Run lint checks.
- Build the debug APK.
- Test all navigation destinations.
- Test lesson completion.
- Test incorrect answers and retries.
- Test audio controls.
- Test persistence after restarting the app.
- Test offline operation.
- Test RTL and LTR rendering.
- Test light and dark modes.
- Check small and large screen sizes.
- Check accessibility and font scaling.
- Check for clipping, overlapping, and layout issues.

Take screenshots of the actual implemented application.

Compare them against the intended visual direction and fix visual defects.

Do not claim success without verification.

11. Final Acceptance Criteria

The redesign is complete only when:

- The brand identity is consistent.
- The icon is integrated into Android resources.
- The logo is integrated into the application.
- All implemented screens use the new design system.
- All existing working functionality remains intact.
- No fake buttons or placeholder screens are introduced.
- Offline operation remains intact.
- Existing learning data remains compatible.
- Tests, lint, and build checks pass.
- The final APK is generated and verified.

Important Restrictions

- Do not publish a release.
- Do not change applicationId.
- Do not delete existing functionality.
- Do not overwrite user data.
- Do not replace actual functionality with static mockups.
- Do not silently change product requirements.
- Do not introduce artificial gamification.
- Do not claim that unfinished audio or curriculum content is complete.

Work directly in the existing repository and follow the mandatory engineering standard.

The objective is a complete, production-quality Habla experience with a distinctive identity and a genuinely usable learning interface.
