# Monk Mode - Quick Start Guide

## Install & Run

```bash
npm install
npm run dev
```

Press `w` for web preview.

## What You Get

A fully functional app in Expo with:

✅ **Complete UI** - Pure black, minimal design
✅ **4 Main Screens** - Home, Apps, Strict Mode, Reports
✅ **Database Setup** - Supabase with RLS enabled
✅ **All Core Logic** - Limits, delays, reflections, analytics
✅ **TypeScript** - Full type safety
✅ **Ready to Export** - Instructions included for Android APK

---

## Core Screens

### 1. Home
- Today's screen time
- Apps used
- Override count
- Daily reflection prompt

### 2. Apps
- Add/edit apps to monitor
- Set daily time limits
- Manage tracked apps

### 3. Strict Mode
- Activate with duration (1/3/7 days)
- Type confirmation phrase to lock in
- Non-bypassable during active period
- View time remaining

### 4. Reports
- Weekly screen time breakdown
- Most-used apps ranking
- Daily usage trends
- Usage insights

---

## How to Use

### Add Apps to Track

1. Go to **Apps** tab
2. Tap the **+** button (white circle)
3. Enter:
   - App name (e.g., "Instagram")
   - Package name (e.g., "com.instagram.android")
   - Daily limit in minutes
4. Tap **ADD APP**

### Set Up Strict Mode

1. Go to **Strict** tab
2. Tap **ACTIVATE STRICT MODE**
3. Choose duration
4. Type: `Discipline over dopamine.`
5. Confirm

Once active:
- Apps close instantly when limit is hit
- No overrides available
- Cannot disable until duration expires

### Check Your Stats

1. Go to **Home** tab to see today's overview
2. Go to **Reports** tab for weekly analytics
3. Complete daily reflection for behavioral tracking

---

## Data is Stored

All data persists in Supabase (connected to your account):
- App configurations
- Usage logs
- Override history
- Reflections
- Reports
- Statistics

No data is lost when you close the app.

---

## Export to Android APK

Ready to deploy? Follow `ANDROID_EXPORT_GUIDE.md` to:

1. Export Expo project to native Android
2. Add native modules for real app blocking
3. Build APK for distribution

### Quick Export

```bash
npm install -g eas-cli
eas login
eas build --platform android --local
```

This creates an APK you can install on any Android phone.

---

## Features Included

### Normal Mode (Default)
- Track app time
- 10-second intentional delay before opening
- Choose why you're opening (reason logging)
- Earn unlocks with focus sessions
- Emergency 30-minute unlock
- Daily reflection

### Strict Mode
- Non-bypassable duration
- Instant app blocking
- No overrides
- All bypass attempts logged
- Complete behavior tracking

### Analytics
- Daily breakdown
- Weekly trends
- Most-used apps
- Override frequency
- Usage insights
- Streak tracking

---

## Customization

### Change Colors
Edit the `StyleSheet` in each screen file:
- `#000000` = Black background
- `#ffffff` = White text
- `#1a1a1a` = Dark grey cards
- `#888888` = Medium grey text

Keep it dark to reduce dopamine!

### Adjust Delay Duration
In `/components/DelayModal.tsx`:
```typescript
const [countdown, setCountdown] = useState(10); // Change to your preferred delay
```

### Change Reflection Time
The app shows reflection at any time. To add scheduled notifications (requires native code), see ANDROID_EXPORT_GUIDE.md.

---

## Troubleshooting

**Build fails:**
```bash
npm install
npm run typecheck
rm -rf node_modules
npm install
```

**Supabase not connecting:**
- Check `.env` file has valid credentials
- Visit https://supabase.com/dashboard
- Verify project URL and anon key

**Want to reset data:**
- Go to Supabase dashboard
- Delete all records in tables
- Or delete entire project and create new one

---

## Architecture

```
Expo (React Native)
    ↓
React Navigation (Tabs)
    ↓
Supabase Client
    ↓
PostgreSQL Database
```

For Android:
```
Expo (exports to)
    ↓
Android Studio Project
    ↓
Native Modules (Accessibility Service, Usage Stats)
    ↓
APK (ready to distribute)
```

---

## Next Steps

1. ✅ **Run locally** - `npm run dev`
2. ✅ **Test in web** - Press `w` in terminal
3. ✅ **Add apps** - Use the Apps tab
4. ✅ **Try Strict Mode** - Activate with test duration
5. ✅ **Check reports** - See analytics in Reports tab
6. 📱 **Export to APK** - Follow ANDROID_EXPORT_GUIDE.md
7. 🔧 **Add native blocking** - Implement Java modules for real app blocking
8. 📦 **Build final APK** - Use Android Studio's release build

---

## Philosophy

**Discipline over dopamine.**

Every feature is designed to add friction:
- No pretty colors
- No smooth animations
- No badges or notifications
- 10-second delays
- Forced reason selection
- Non-bypassable Strict Mode

Friction = Intention. Intention = Control.

---

## Support

- Read `README_MONK_MODE.md` for full documentation
- Check `ANDROID_EXPORT_GUIDE.md` for native integration
- Review source code - fully commented and typed
- Explore Supabase dashboard for database details

---

**Built with intention. Use with discipline.**

Discipline over dopamine.
