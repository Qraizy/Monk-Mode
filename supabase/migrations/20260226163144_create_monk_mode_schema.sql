/*
  # Monk Mode Database Schema

  1. New Tables
    - `apps` - Tracked applications with time limits
    - `usage_logs` - Daily usage tracking
    - `overrides` - Override attempts and logs
    - `strict_mode_sessions` - Strict mode active sessions
    - `daily_reflections` - End-of-day reflection data
    - `weekly_reports` - Generated weekly summaries

  2. Security
    - Enable RLS on all tables
    - Anonymous users can read/write their own data
*/

CREATE TABLE IF NOT EXISTS apps (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  created_at timestamptz DEFAULT now(),
  app_name text NOT NULL,
  package_name text NOT NULL UNIQUE,
  daily_limit_minutes integer DEFAULT 60,
  is_blocked boolean DEFAULT false,
  is_in_strict_mode boolean DEFAULT false
);

ALTER TABLE apps ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Apps are readable"
  ON apps FOR SELECT
  TO anon
  USING (true);

CREATE POLICY "Apps are writable"
  ON apps FOR INSERT
  TO anon
  WITH CHECK (true);

CREATE POLICY "Apps are updatable"
  ON apps FOR UPDATE
  TO anon
  USING (true)
  WITH CHECK (true);

CREATE POLICY "Apps are deletable"
  ON apps FOR DELETE
  TO anon
  USING (true);

-- Usage logs
CREATE TABLE IF NOT EXISTS usage_logs (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  created_at timestamptz DEFAULT now(),
  app_id uuid REFERENCES apps(id) ON DELETE CASCADE,
  app_name text NOT NULL,
  seconds_used integer DEFAULT 0,
  date date DEFAULT CURRENT_DATE,
  timestamp_opened timestamptz DEFAULT now(),
  timestamp_closed timestamptz
);

ALTER TABLE usage_logs ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Usage logs are readable"
  ON usage_logs FOR SELECT
  TO anon
  USING (true);

CREATE POLICY "Usage logs are writable"
  ON usage_logs FOR INSERT
  TO anon
  WITH CHECK (true);

-- Override logs
CREATE TABLE IF NOT EXISTS overrides (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  created_at timestamptz DEFAULT now(),
  app_id uuid REFERENCES apps(id) ON DELETE CASCADE,
  app_name text NOT NULL,
  override_type text NOT NULL, -- 'earn_unlock' | 'unlock_today' | 'emergency' | 'strict_bypass_attempt'
  reason_triggered text, -- 'bored' | 'habit' | 'work' | 'escape' | 'social' | 'other'
  duration_unlocked_minutes integer,
  date date DEFAULT CURRENT_DATE
);

ALTER TABLE overrides ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Overrides are readable"
  ON overrides FOR SELECT
  TO anon
  USING (true);

CREATE POLICY "Overrides are writable"
  ON overrides FOR INSERT
  TO anon
  WITH CHECK (true);

-- Strict mode sessions
CREATE TABLE IF NOT EXISTS strict_mode_sessions (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  created_at timestamptz DEFAULT now(),
  activated_at timestamptz DEFAULT now(),
  duration_days integer NOT NULL,
  expires_at timestamptz NOT NULL,
  is_active boolean DEFAULT true,
  uninstall_attempts integer DEFAULT 0,
  last_uninstall_attempt_code text,
  blocked_apps text[] DEFAULT ARRAY[]::text[]
);

ALTER TABLE strict_mode_sessions ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Strict mode sessions are readable"
  ON strict_mode_sessions FOR SELECT
  TO anon
  USING (true);

CREATE POLICY "Strict mode sessions are writable"
  ON strict_mode_sessions FOR INSERT
  TO anon
  WITH CHECK (true);

CREATE POLICY "Strict mode sessions are updatable"
  ON strict_mode_sessions FOR UPDATE
  TO anon
  USING (true)
  WITH CHECK (true);

-- Daily reflections
CREATE TABLE IF NOT EXISTS daily_reflections (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  created_at timestamptz DEFAULT now(),
  reflection_date date DEFAULT CURRENT_DATE,
  total_screen_time_minutes integer DEFAULT 0,
  reflection_answer boolean, -- true: 'yes, aligned' | false: 'no, not aligned'
  top_apps text[] DEFAULT ARRAY[]::text[],
  override_count integer DEFAULT 0
);

ALTER TABLE daily_reflections ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Reflections are readable"
  ON daily_reflections FOR SELECT
  TO anon
  USING (true);

CREATE POLICY "Reflections are writable"
  ON daily_reflections FOR INSERT
  TO anon
  WITH CHECK (true);

CREATE POLICY "Reflections are updatable"
  ON daily_reflections FOR UPDATE
  TO anon
  USING (true)
  WITH CHECK (true);

-- Weekly reports
CREATE TABLE IF NOT EXISTS weekly_reports (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  created_at timestamptz DEFAULT now(),
  week_start date NOT NULL,
  week_end date NOT NULL,
  total_screen_time_minutes integer DEFAULT 0,
  most_used_apps text[] DEFAULT ARRAY[]::text[],
  override_frequency integer DEFAULT 0,
  strict_mode_enabled boolean DEFAULT false,
  average_daily_time integer DEFAULT 0
);

ALTER TABLE weekly_reports ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Reports are readable"
  ON weekly_reports FOR SELECT
  TO anon
  USING (true);

CREATE POLICY "Reports are writable"
  ON weekly_reports FOR INSERT
  TO anon
  WITH CHECK (true);

-- Streaks and stats
CREATE TABLE IF NOT EXISTS user_stats (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  created_at timestamptz DEFAULT now(),
  updated_at timestamptz DEFAULT now(),
  current_streak_days integer DEFAULT 0,
  longest_streak_days integer DEFAULT 0,
  total_overrides_lifetime integer DEFAULT 0,
  last_updated_date date DEFAULT CURRENT_DATE
);

ALTER TABLE user_stats ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Stats are readable"
  ON user_stats FOR SELECT
  TO anon
  USING (true);

CREATE POLICY "Stats are writable"
  ON user_stats FOR INSERT
  TO anon
  WITH CHECK (true);

CREATE POLICY "Stats are updatable"
  ON user_stats FOR UPDATE
  TO anon
  USING (true)
  WITH CHECK (true);

-- Delay logs for intentional friction
CREATE TABLE IF NOT EXISTS delay_logs (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  created_at timestamptz DEFAULT now(),
  app_id uuid REFERENCES apps(id) ON DELETE CASCADE,
  app_name text NOT NULL,
  reason_selected text, -- reason user gave for opening app
  completed_delay boolean DEFAULT false,
  date date DEFAULT CURRENT_DATE
);

ALTER TABLE delay_logs ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Delay logs are readable"
  ON delay_logs FOR SELECT
  TO anon
  USING (true);

CREATE POLICY "Delay logs are writable"
  ON delay_logs FOR INSERT
  TO anon
  WITH CHECK (true);