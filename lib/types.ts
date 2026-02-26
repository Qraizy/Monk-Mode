export interface App {
  id: string;
  app_name: string;
  package_name: string;
  daily_limit_minutes: number;
  is_blocked: boolean;
  is_in_strict_mode: boolean;
  created_at: string;
}

export interface UsageLog {
  id: string;
  app_id: string;
  app_name: string;
  seconds_used: number;
  date: string;
  timestamp_opened: string;
  timestamp_closed: string | null;
}

export interface Override {
  id: string;
  app_id: string;
  app_name: string;
  override_type: 'earn_unlock' | 'unlock_today' | 'emergency' | 'strict_bypass_attempt';
  reason_triggered?: string;
  duration_unlocked_minutes?: number;
  date: string;
  created_at: string;
}

export interface StrictModeSession {
  id: string;
  activated_at: string;
  duration_days: number;
  expires_at: string;
  is_active: boolean;
  uninstall_attempts: number;
  last_uninstall_attempt_code?: string;
  blocked_apps: string[];
  created_at: string;
}

export interface DailyReflection {
  id: string;
  reflection_date: string;
  total_screen_time_minutes: number;
  reflection_answer: boolean | null;
  top_apps: string[];
  override_count: number;
  created_at: string;
}

export interface WeeklyReport {
  id: string;
  week_start: string;
  week_end: string;
  total_screen_time_minutes: number;
  most_used_apps: string[];
  override_frequency: number;
  strict_mode_enabled: boolean;
  average_daily_time: number;
  created_at: string;
}

export interface UserStats {
  id: string;
  current_streak_days: number;
  longest_streak_days: number;
  total_overrides_lifetime: number;
  last_updated_date: string;
  created_at: string;
  updated_at: string;
}

export type ReasonForOpening = 'bored' | 'habit' | 'work' | 'escape' | 'social' | 'other';
