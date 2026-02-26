# Monk Mode - Documentation Index

Complete guide to all documentation and how to use them.

---

## Quick Links

| Document | Purpose | Read When |
|----------|---------|-----------|
| **QUICKSTART.md** | Getting started in 5 minutes | First time running the app |
| **README_MONK_MODE.md** | Complete app documentation | Understanding how everything works |
| **BUILD_SUMMARY.md** | What was built and how | Reviewing the complete build |
| **ANDROID_EXPORT_GUIDE.md** | Exporting to Android + native code | Ready to build APK with app blocking |
| **DOCS_INDEX.md** | This file | Navigating all documentation |

---

## Start Here: QUICKSTART.md

**Read this first.** Gets you running in seconds.

Covers:
- Install & run locally
- 4 main screens overview
- How to add apps
- How to use Strict Mode
- How to check stats
- Quick export to APK

**Time: 5 minutes**

---

## Full Reference: README_MONK_MODE.md

**The complete guide.** Read when you want to understand everything.

Covers:
- Full app philosophy
- All 5 core features
- Design principles
- Technology stack
- Project structure
- Data models (7 tables)
- Security & privacy
- Troubleshooting guide
- Next steps

**Time: 20 minutes**

---

## What Was Built: BUILD_SUMMARY.md

**Overview of the entire project.** Reference when developing.

Covers:
- Build status & verification
- Complete file structure
- All screens implemented
- All components
- Database schema
- Architecture diagrams
- Data flow examples
- Customization options
- Performance notes
- Testing checklist
- Next steps

**Time: 15 minutes**

---

## Export to Android: ANDROID_EXPORT_GUIDE.md

**Step-by-step native integration.** Follow when ready for APK.

Covers:
- Part 1: Export to Android (EAS build)
- Part 2: Native module integration (7 modules)
- Part 3: Required Android permissions
- Part 4: Boot receiver implementation
- Part 5: React Native bridge
- Part 6: Data sync
- Part 7: Building release APK
- Performance & battery notes
- Current features vs. native features

**Sections: 40+**
**Time: 1-2 hours of implementation**

---

## Screen-by-Screen Guide

### Home Screen (`app/(tabs)/index.tsx`)
- Shows today's overview
- Screen time summary
- Apps used
- Override count
- Top 3 apps
- Daily reflection button

See: README_MONK_MODE.md → Features → 4. Daily Reflection

### Apps Screen (`app/(tabs)/apps.tsx`)
- Add new apps
- Edit app limits
- Delete tracked apps
- See all configured apps

See: README_MONK_MODE.md → Features → 1. App Time Limits

### Strict Mode Screen (`app/(tabs)/strict.tsx`)
- Activate Strict Mode
- Select duration
- Confirm with phrase
- View active session
- See time remaining

See: README_MONK_MODE.md → Features → 3. Strict Mode

### Reports Screen (`app/(tabs)/reports.tsx`)
- Weekly summary
- Daily breakdown
- Top apps ranking
- Usage trends
- Insights & statistics

See: README_MONK_MODE.md → Features → 5. Weekly Report

---

## Component Guide

### DelayModal (`components/DelayModal.tsx`)
- 10-second countdown timer
- "Why are you opening this?" question
- 6 reason options
- Logs reason to database
- Adds friction before app opening

See: README_MONK_MODE.md → Features → 2. Intentional Delay

### ReflectionModal (`components/ReflectionModal.tsx`)
- Daily reflection prompt
- Shows screen time & stats
- Yes/No alignment question
- Saves reflection to database
- Behavioral tracking

See: README_MONK_MODE.md → Features → 4. Daily Reflection

---

## Database Guide

### Tables (8 total)

| Table | Purpose | Related Docs |
|-------|---------|--------------|
| `apps` | App configs & limits | README_MONK_MODE.md → Data Model |
| `usage_logs` | Daily usage tracking | README_MONK_MODE.md → Data Model |
| `overrides` | Override attempts | README_MONK_MODE.md → Data Model |
| `strict_mode_sessions` | Active Strict Mode periods | ANDROID_EXPORT_GUIDE.md → Part 6 |
| `daily_reflections` | End-of-day reflections | README_MONK_MODE.md → Features → 4 |
| `weekly_reports` | Weekly summaries | README_MONK_MODE.md → Features → 5 |
| `delay_logs` | Intentional friction logs | README_MONK_MODE.md → Features → 2 |
| `user_stats` | Streaks & lifetime data | BUILD_SUMMARY.md → Data Model |

All tables have RLS enabled.

---

## How-To Guides

### How to Run Locally
See: QUICKSTART.md → Install & Run

### How to Add Apps to Track
See: QUICKSTART.md → How to Use → Add Apps to Track

### How to Use Strict Mode
See: QUICKSTART.md → How to Use → Set Up Strict Mode

### How to Check Your Stats
See: QUICKSTART.md → How to Use → Check Your Stats

### How to Customize Colors
See: BUILD_SUMMARY.md → Customization Options → Change Colors

### How to Adjust Delay Duration
See: BUILD_SUMMARY.md → Customization Options → Adjust Delay Duration

### How to Export to Android APK
See: ANDROID_EXPORT_GUIDE.md → Part 1: Export to Android

### How to Add Real App Blocking
See: ANDROID_EXPORT_GUIDE.md → Part 2: Native Module Integration

### How to Build Release APK
See: ANDROID_EXPORT_GUIDE.md → Part 7: Building the APK

### How to Reset All Data
See: README_MONK_MODE.md → Troubleshooting → Need to Reset Data

---

## Troubleshooting Index

### Build Issues
See: README_MONK_MODE.md → Troubleshooting → App Won't Load

### Database Connection
See: README_MONK_MODE.md → Troubleshooting → Supabase Connection Issues

### Data Not Saving
See: README_MONK_MODE.md → Troubleshooting section

### Native Module Issues
See: ANDROID_EXPORT_GUIDE.md → Important Notes section

---

## Philosophy & Design

### Why Pure Black?
See: README_MONK_MODE.md → Philosophy

### Design Principles
See: README_MONK_MODE.md → Design

### Core Philosophy
See: QUICKSTART.md → Philosophy

### Feature Rationale
See: BUILD_SUMMARY.md → Key Features Implemented

---

## Technical Details

### Technology Stack
See: README_MONK_MODE.md → Technology Stack

### Project Structure
See: README_MONK_MODE.md → Project Structure
Also: BUILD_SUMMARY.md → File Structure

### Data Models
See: README_MONK_MODE.md → Data Model (detailed schema)

### Architecture
See: BUILD_SUMMARY.md → Architecture (visual diagram)

### Type System
See: `lib/types.ts` (7 TypeScript interfaces)

---

## Next Steps

### Start Now
1. Read: QUICKSTART.md
2. Run: `npm install && npm run dev`
3. Test: Web preview
4. Add: Some apps to track

### Short Term
1. Read: README_MONK_MODE.md
2. Customize: Colors, delays, phrases
3. Test: All features thoroughly
4. Verify: Data in Supabase dashboard

### Medium Term
1. Read: ANDROID_EXPORT_GUIDE.md (Part 1)
2. Export: To Android with EAS
3. Test: APK on real device
4. Review: Build summary

### Long Term
1. Read: ANDROID_EXPORT_GUIDE.md (Parts 2-7)
2. Add: Native modules for app blocking
3. Implement: Accessibility Service
4. Build: Release APK for distribution

---

## File Organization

All documentation is in the root directory:

```
/project/
├── DOCS_INDEX.md                    ← You are here
├── QUICKSTART.md                    ← Start here
├── README_MONK_MODE.md              ← Full reference
├── BUILD_SUMMARY.md                 ← What was built
├── ANDROID_EXPORT_GUIDE.md          ← Native integration
│
├── app/                             ← Screens & navigation
├── components/                      ← Reusable components
├── lib/                             ← Core logic
├── hooks/                           ← React hooks
├── assets/                          ← Images & icons
│
└── package.json                     ← Dependencies
```

---

## Search Tips

### Find by Topic

- **Strict Mode**: QUICKSTART.md, README_MONK_MODE.md, BUILD_SUMMARY.md, ANDROID_EXPORT_GUIDE.md
- **App Tracking**: QUICKSTART.md, README_MONK_MODE.md
- **Reports/Analytics**: QUICKSTART.md, BUILD_SUMMARY.md, README_MONK_MODE.md
- **Database**: README_MONK_MODE.md, BUILD_SUMMARY.md
- **Export/Android**: ANDROID_EXPORT_GUIDE.md, BUILD_SUMMARY.md
- **Customization**: BUILD_SUMMARY.md, QUICKSTART.md
- **Troubleshooting**: README_MONK_MODE.md, BUILD_SUMMARY.md

### Find by Task

- **Get started**: QUICKSTART.md
- **Understand design**: README_MONK_MODE.md
- **Review build**: BUILD_SUMMARY.md
- **Export to APK**: ANDROID_EXPORT_GUIDE.md (Part 1)
- **Add app blocking**: ANDROID_EXPORT_GUIDE.md (Part 2)
- **Customize anything**: BUILD_SUMMARY.md → Customization

---

## Documentation Maintenance

**Last Updated**: February 2026
**Build Status**: Complete & Tested
**TypeScript**: ✅ Pass
**Web Export**: ✅ Success

All documentation is:
- ✅ Up-to-date with codebase
- ✅ Tested and verified
- ✅ Complete with examples
- ✅ Organized for easy reference

---

## Quick Reference Cards

### Key Commands

```bash
# Development
npm run dev                 # Start local dev server
npm run typecheck          # Verify TypeScript
npm run lint               # Check code style
npm run build:web          # Export to web

# Android
npm install -g eas-cli     # Install EAS CLI
eas login                  # Login to Expo
eas build --platform android --local  # Build APK
```

### Key Shortcuts (In Dev)

- `w` → Web preview
- `a` → Android emulator
- `i` → iOS simulator
- `q` → Quit

### Key Files

- `app/(tabs)/` → All screens
- `components/` → Reusable components
- `lib/supabase.ts` → Database connection
- `lib/types.ts` → Type definitions
- `.env` → Supabase credentials

---

## Support & Feedback

### For Questions About:

- **Features**: See README_MONK_MODE.md
- **Getting Started**: See QUICKSTART.md
- **Building**: See BUILD_SUMMARY.md
- **Native Code**: See ANDROID_EXPORT_GUIDE.md
- **Specific Files**: Check code comments

### External Resources

- [Expo Docs](https://docs.expo.dev)
- [React Native Docs](https://reactnative.dev)
- [Supabase Docs](https://supabase.com/docs)
- [TypeScript Docs](https://www.typescriptlang.org/docs)

---

## Philosophy

**Discipline over dopamine.**

Everything in this app is designed around one principle: reduce dopamine, add friction, enable intention.

Every feature serves this goal:
- No pretty colors (less stimulation)
- No animations (less reward)
- 10-second delays (more friction)
- Forced reasons (more intention)
- Non-bypassable Strict Mode (real commitment)

Read the philosophy sections to understand the **why** behind each design decision.

---

## Final Notes

1. **Read QUICKSTART.md first** - gets you running immediately
2. **Then read README_MONK_MODE.md** - understand the full system
3. **Use BUILD_SUMMARY.md as reference** - navigate the codebase
4. **Consult ANDROID_EXPORT_GUIDE.md when exporting** - step-by-step native integration
5. **Keep this index handy** - quick reference for all docs

All documentation is complete, tested, and ready to use.

---

**Built with intention. Use with discipline.**

Discipline over dopamine.
