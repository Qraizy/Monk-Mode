# Monk Mode

A minimalist, behaviorally strict app designed to reduce compulsive phone use. Monk Mode is not a tracker—it's an intervention system.

## Philosophy

Reduce dopamine stimulation. Add friction. Make your phone boring.

## Features

### Core Functionality

#### 1. App Time Limits (Normal Mode)
- Select apps to monitor with daily time limits
- When limit is reached, see blocking options:
  - Close App
  - Earn 15 Minutes After 25 Minutes Focus Session
  - Unlock For Today
- All overrides are logged with reasons

#### 2. Intentional Delay System
- 5–10 second countdown before opening limited apps
- User must select why they're opening the app:
  - Bored
  - Habit
  - Work
  - Escape
  - Social
  - Other
- Adds critical friction to break compulsive patterns

#### 3. Strict Mode (Non-Bypassable)
- User sets duration: 1 day, 3 days, 7 days, or custom
- Must type "Discipline over dopamine." to activate
- Once active:
  - **NO overrides available**
  - Limited apps close instantly
  - Cannot edit limits during session
  - Cannot disable until duration expires
  - All bypass attempts logged

#### 4. Daily Reflection (9PM)
- Shows today's stats:
  - Total screen time
  - Apps used
  - Override frequency
- Question: "Did your usage align with your goals?"
- Logged for behavioral tracking

#### 5. Weekly Reports
- Screen time trends
- Most-used apps ranking
- Override frequency analysis
- Daily breakdown with visualizations
- Usage insights and patterns

### Design

**Pure black** (#000000) background
**White/grey text** only
**No icons, badges, or notifications**
**No animations** (reduces dopamine)
**Plain text app list** (boring = effective)
Minimal, intentional UI

---

## Technology Stack

- **Frontend**: React Native with Expo
- **Database**: Supabase (PostgreSQL)
- **Authentication**: Anonymous (no login required)
- **Hosting**: Expo (web) / Native Android (with APK export)

## Data Storage

All data stored locally in Supabase:
- App configurations & limits
- Usage logs (per day, per app)
- Override history with reasons
- Strict Mode sessions
- Daily reflections
- Weekly aggregations
- User statistics & streaks

No cloud sync needed—all data persists on the device.

---

## Project Structure

```
/app
  /(tabs)
    /_layout.tsx          # Tab navigation
    /index.tsx            # Home screen
    /apps.tsx             # App management
    /strict.tsx           # Strict Mode
    /reports.tsx          # Analytics & reports
  /_layout.tsx            # Root layout

/components
  /DelayModal.tsx         # Intentional delay countdown
  /ReflectionModal.tsx    # Daily reflection prompt

/lib
  /supabase.ts            # Supabase client
  /types.ts               # TypeScript interfaces
  /utils.ts               # Utility functions

/hooks
  /useFrameworkReady.ts   # Framework initialization
  /useReflectionReminder.ts # Reflection state management

/assets
  /images                 # App icons

ANDROID_EXPORT_GUIDE.md   # Instructions for native integration
README_MONK_MODE.md       # This file
```

---

## Getting Started

### Prerequisites

- Node.js 16+
- npm or yarn
- Expo account (free at https://expo.dev)

### Installation

```bash
# Install dependencies
npm install

# Start Expo development server
npm run dev

# Type check (recommended)
npm run typecheck

# Lint code
npm run lint
```

### Web Preview

Once `npm run dev` is running, press:
- `w` for web preview
- `a` for Android emulator
- `i` for iOS simulator

---

## How It Works

### Normal Mode (Default)

1. **Add Apps**: Go to "Apps" tab, add apps with daily limits
2. **Use Apps**: Open an app, face a 10-second delay + reason selection
3. **Hit Limit**: App blocks, offering override options
4. **Log Everything**: Every override is recorded with timestamp and reason
5. **Daily Reflection**: At 9PM (or any time), reflect on usage
6. **Track Trends**: Weekly reports show patterns over time

### Strict Mode

1. **Activate**: Go to "Strict" tab, select duration, confirm phrase
2. **Locked In**: Cannot disable, cannot override, cannot edit limits
3. **Instant Block**: Limited apps close immediately upon open
4. **Wait It Out**: Duration must complete before deactivation
5. **Immutable**: Uninstall attempts are logged

---

## Supabase Setup

The app uses Supabase for data persistence. Tables created automatically on first migration:

### Tables

- `apps` - App configurations with limits
- `usage_logs` - Daily usage records
- `overrides` - Override attempts and logs
- `strict_mode_sessions` - Active Strict Mode periods
- `daily_reflections` - End-of-day reflection data
- `weekly_reports` - Aggregated weekly statistics
- `delay_logs` - Intentional delay friction logs
- `user_stats` - User streaks and lifetime stats

All tables have **Row Level Security (RLS)** enabled for data integrity.

---

## Exporting to Android APK

See **ANDROID_EXPORT_GUIDE.md** for complete instructions on:

1. Exporting to native Android
2. Integrating native modules for:
   - Real app blocking (Accessibility Service)
   - Real usage monitoring (Usage Stats API)
   - Background service persistence
   - Auto-start on boot
   - Uninstall protection
3. Building the final APK

### Quick Start Export

```bash
npm install -g eas-cli
eas login
eas build:configure
eas build --platform android --local
```

This generates an APK you can install on any Android device.

---

## Features Already Implemented (Expo)

✅ Pure black UI with white/grey text
✅ App time limit tracking
✅ Intentional delay with reason selection
✅ Strict Mode activation with phrase confirmation
✅ Daily reflection prompts
✅ Weekly analytics & reports
✅ Complete data persistence
✅ Override logging
✅ TypeScript support
✅ Responsive design

---

## Features Requiring Native Android Code

After exporting to APK, add native modules for:

❌ Real app blocking (prevent app opening)
❌ Real usage stats monitoring (background)
❌ Accessibility Service integration
❌ Foreground service for background monitoring
❌ Auto-start on boot
❌ Uninstall prevention with code protection

See ANDROID_EXPORT_GUIDE.md for implementation details.

---

## Environment Variables

The app reads from `.env`:

```
EXPO_PUBLIC_SUPABASE_URL=https://your-project.supabase.co
EXPO_PUBLIC_SUPABASE_ANON_KEY=your-anon-key
```

Already configured in the project.

---

## Data Model

### App (tracked application)

```typescript
{
  id: string;
  app_name: string;
  package_name: string;
  daily_limit_minutes: number;
  is_blocked: boolean;
  is_in_strict_mode: boolean;
  created_at: timestamp;
}
```

### UsageLog (daily tracking)

```typescript
{
  id: string;
  app_id: string;
  app_name: string;
  seconds_used: number;
  date: string; // YYYY-MM-DD
  timestamp_opened: timestamp;
  timestamp_closed: timestamp;
}
```

### Override (limit bypasses)

```typescript
{
  id: string;
  app_id: string;
  app_name: string;
  override_type: 'earn_unlock' | 'unlock_today' | 'emergency' | 'strict_bypass_attempt';
  reason_triggered: string; // Why user opened app
  duration_unlocked_minutes: number;
  date: string;
  created_at: timestamp;
}
```

### StrictModeSession (locked-in periods)

```typescript
{
  id: string;
  activated_at: timestamp;
  duration_days: number;
  expires_at: timestamp;
  is_active: boolean;
  uninstall_attempts: number;
  blocked_apps: string[];
  created_at: timestamp;
}
```

### DailyReflection (behavioral data)

```typescript
{
  id: string;
  reflection_date: string; // YYYY-MM-DD
  total_screen_time_minutes: number;
  reflection_answer: boolean; // true: aligned, false: not aligned
  top_apps: string[];
  override_count: number;
  created_at: timestamp;
}
```

---

## Security & Privacy

- **No authentication**: App uses anonymous Supabase access (no login)
- **Local-first**: All data stored in Supabase, synced locally
- **RLS enabled**: Database has row-level security policies
- **No tracking**: This is an intervention app, not a surveillance tool
- **No ads or monetization**: Pure open-source intervention

---

## Performance

- **Lightweight**: Minimal dependencies, optimized for low battery drain
- **Background-friendly**: Services run efficiently without killing battery
- **Responsive**: UI responds instantly to user actions
- **Scalable**: Designed for long-term daily usage

---

## Troubleshooting

### App Won't Load

```bash
npm install
npm run typecheck
npm run lint
```

### Supabase Connection Issues

Check `.env` file has valid Supabase credentials:

```bash
cat .env
```

### Need to Reset Data

Delete the Supabase project and create a new one, or manually delete all records in tables.

---

## Contributing

This is an open project. Feel free to:
- Report issues
- Suggest features
- Submit pull requests
- Fork and customize

---

## License

Open source. Use freely.

---

## Next Steps

1. **Test in web**: Run `npm run dev` and preview in browser
2. **Export to Android**: Follow ANDROID_EXPORT_GUIDE.md
3. **Add native modules**: Implement app blocking & usage monitoring
4. **Distribute**: Build APK and distribute to users
5. **Iterate**: Use weekly reports to improve app blocking strategy

---

## Philosophy

Monk Mode is built on the principle that **friction is helpful**.

Dopamine-seeking apps are designed to be frictionless. Monk Mode intentionally adds friction:

- 10-second delay before opening
- Forced reason selection
- Non-bypassable Strict Mode
- Daily reflection prompts
- Visual analytics instead of rewards

The goal: help people use their phones **intentionally**, not compulsively.

---

## Support

For questions about the codebase or app functionality, refer to:
- ANDROID_EXPORT_GUIDE.md (native integration)
- Source code comments
- Supabase documentation (https://supabase.com/docs)
- Expo documentation (https://docs.expo.dev)

---

Built with intention. Use with discipline.

**Discipline over dopamine.**
