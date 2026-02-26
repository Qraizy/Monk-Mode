import { useState, useCallback } from 'react';
import {
  View,
  StyleSheet,
  Text,
  ScrollView,
  TouchableOpacity,
  ActivityIndicator,
} from 'react-native';
import { supabase } from '@/lib/supabase';
import { getTodayDate, getWeekStartDate, formatMinutes, getMostUsedApps } from '@/lib/utils';
import { useFocusEffect } from '@react-navigation/native';
import { Calendar, TrendingDown } from 'lucide-react-native';

interface ReportData {
  weekTotalMinutes: number;
  weekDays: {
    date: string;
    minutes: number;
    appCount: number;
  }[];
  topAppsWeek: string[];
  totalOverridesWeek: number;
  trend: 'improving' | 'declining' | 'stable';
}

export default function ReportsScreen() {
  const [data, setData] = useState<ReportData>({
    weekTotalMinutes: 0,
    weekDays: [],
    topAppsWeek: [],
    totalOverridesWeek: 0,
    trend: 'stable',
  });
  const [loading, setLoading] = useState(true);
  const [selectedView, setSelectedView] = useState<'week' | 'trends'>('week');

  const loadReports = useCallback(async () => {
    try {
      setLoading(true);

      const weekStart = getWeekStartDate();
      const today = getTodayDate();

      const { data: weekLogs } = await supabase
        .from('usage_logs')
        .select('*')
        .gte('date', weekStart)
        .lte('date', today);

      const { data: weekOverrides } = await supabase
        .from('overrides')
        .select('*')
        .gte('date', weekStart)
        .lte('date', today);

      if (!weekLogs) return;

      const weekTotalMinutes = Math.round(
        weekLogs.reduce((sum, log) => sum + log.seconds_used, 0) / 60
      );

      const dayMap: { [key: string]: { minutes: number; apps: Set<string> } } = {};
      weekLogs.forEach((log) => {
        if (!dayMap[log.date]) {
          dayMap[log.date] = { minutes: 0, apps: new Set() };
        }
        dayMap[log.date].minutes += log.seconds_used / 60;
        dayMap[log.date].apps.add(log.app_name);
      });

      const weekDays = Object.entries(dayMap)
        .map(([date, { minutes, apps }]) => ({
          date,
          minutes: Math.round(minutes),
          appCount: apps.size,
        }))
        .sort((a, b) => new Date(a.date).getTime() - new Date(b.date).getTime());

      const topAppsWeek = getMostUsedApps(weekLogs, 5);

      const trend =
        weekDays.length >= 3
          ? weekDays[weekDays.length - 1].minutes < weekDays[0].minutes
            ? 'improving'
            : weekDays[weekDays.length - 1].minutes > weekDays[0].minutes
              ? 'declining'
              : 'stable'
          : 'stable';

      setData({
        weekTotalMinutes,
        weekDays,
        topAppsWeek,
        totalOverridesWeek: weekOverrides?.length || 0,
        trend,
      });
    } catch (error) {
      console.error('Error loading reports:', error);
    } finally {
      setLoading(false);
    }
  }, []);

  useFocusEffect(
    useCallback(() => {
      loadReports();
    }, [loadReports])
  );

  if (loading) {
    return (
      <View style={styles.container}>
        <ActivityIndicator size="large" color="#ffffff" />
      </View>
    );
  }

  return (
    <View style={styles.container}>
      <ScrollView contentContainerStyle={styles.content}>
        <View style={styles.header}>
          <Text style={styles.title}>REPORTS</Text>
          <Text style={styles.subtitle}>Weekly analytics and trends</Text>
        </View>

        <View style={styles.viewToggle}>
          <TouchableOpacity
            style={[styles.toggleButton, selectedView === 'week' && styles.toggleButtonActive]}
            onPress={() => setSelectedView('week')}
          >
            <Text
              style={[
                styles.toggleButtonText,
                selectedView === 'week' && styles.toggleButtonTextActive,
              ]}
            >
              THIS WEEK
            </Text>
          </TouchableOpacity>
          <TouchableOpacity
            style={[styles.toggleButton, selectedView === 'trends' && styles.toggleButtonActive]}
            onPress={() => setSelectedView('trends')}
          >
            <Text
              style={[
                styles.toggleButtonText,
                selectedView === 'trends' && styles.toggleButtonTextActive,
              ]}
            >
              TRENDS
            </Text>
          </TouchableOpacity>
        </View>

        {selectedView === 'week' ? (
          <>
            <View style={styles.summaryCard}>
              <View style={styles.summaryItem}>
                <Text style={styles.summaryLabel}>WEEK TOTAL</Text>
                <Text style={styles.summaryValue}>{formatMinutes(data.weekTotalMinutes)}</Text>
              </View>

              <View style={styles.divider} />

              <View style={styles.summaryItem}>
                <Text style={styles.summaryLabel}>OVERRIDES</Text>
                <Text style={styles.summaryValue}>{data.totalOverridesWeek}</Text>
              </View>
            </View>

            <View style={styles.section}>
              <Text style={styles.sectionTitle}>DAILY BREAKDOWN</Text>
              {data.weekDays.length === 0 ? (
                <Text style={styles.emptyText}>No data yet</Text>
              ) : (
                <View style={styles.daysList}>
                  {data.weekDays.map((day, idx) => (
                    <View key={idx} style={styles.dayItem}>
                      <View style={styles.dayInfo}>
                        <Text style={styles.dayDate}>
                          {new Date(day.date).toLocaleDateString('en-US', {
                            weekday: 'short',
                            month: 'short',
                            day: 'numeric',
                          })}
                        </Text>
                        <Text style={styles.dayApps}>{day.appCount} apps</Text>
                      </View>
                      <View style={styles.dayBar}>
                        <View
                          style={[
                            styles.dayBarFill,
                            {
                              width: `${Math.min((day.minutes / 120) * 100, 100)}%`,
                            },
                          ]}
                        />
                      </View>
                      <Text style={styles.dayTime}>{formatMinutes(day.minutes)}</Text>
                    </View>
                  ))}
                </View>
              )}
            </View>

            {data.topAppsWeek.length > 0 && (
              <View style={styles.section}>
                <Text style={styles.sectionTitle}>TOP APPS</Text>
                <View style={styles.appsList}>
                  {data.topAppsWeek.map((app, idx) => (
                    <View key={idx} style={styles.appItem}>
                      <View style={styles.appRank}>
                        <Text style={styles.appRankText}>{idx + 1}</Text>
                      </View>
                      <Text style={styles.appName}>{app}</Text>
                    </View>
                  ))}
                </View>
              </View>
            )}
          </>
        ) : (
          <>
            <View style={styles.trendCard}>
              <View style={styles.trendIcon}>
                <TrendingDown size={28} color="#ffffff" strokeWidth={1.5} />
              </View>
              <View style={styles.trendInfo}>
                <Text style={styles.trendLabel}>TREND</Text>
                <Text style={styles.trendValue}>
                  {data.trend === 'improving'
                    ? 'Improving'
                    : data.trend === 'declining'
                      ? 'Declining'
                      : 'Stable'}
                </Text>
              </View>
            </View>

            <View style={styles.section}>
              <Text style={styles.sectionTitle}>INSIGHTS</Text>
              <View style={styles.insights}>
                <View style={styles.insight}>
                  <Text style={styles.insightTitle}>Average Daily Usage</Text>
                  <Text style={styles.insightValue}>
                    {formatMinutes(Math.round(data.weekTotalMinutes / Math.max(data.weekDays.length, 1)))}
                  </Text>
                </View>

                <View style={styles.insight}>
                  <Text style={styles.insightTitle}>Most Active Day</Text>
                  <Text style={styles.insightValue}>
                    {data.weekDays.length > 0
                      ? formatMinutes(Math.max(...data.weekDays.map((d) => d.minutes)))
                      : '-'}
                  </Text>
                </View>

                <View style={styles.insight}>
                  <Text style={styles.insightTitle}>Least Active Day</Text>
                  <Text style={styles.insightValue}>
                    {data.weekDays.length > 0
                      ? formatMinutes(Math.min(...data.weekDays.map((d) => d.minutes)))
                      : '-'}
                  </Text>
                </View>

                <View style={styles.insight}>
                  <Text style={styles.insightTitle}>Total Overrides</Text>
                  <Text style={styles.insightValue}>{data.totalOverridesWeek}</Text>
                </View>
              </View>
            </View>
          </>
        )}
      </ScrollView>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#000000',
  },
  content: {
    padding: 16,
    paddingBottom: 32,
  },
  header: {
    marginBottom: 24,
    marginTop: 16,
  },
  title: {
    fontSize: 28,
    fontWeight: '700',
    color: '#ffffff',
    letterSpacing: 3,
    marginBottom: 8,
  },
  subtitle: {
    fontSize: 13,
    color: '#888888',
  },
  viewToggle: {
    flexDirection: 'row',
    gap: 8,
    marginBottom: 24,
  },
  toggleButton: {
    flex: 1,
    paddingVertical: 10,
    borderWidth: 1,
    borderColor: '#333333',
    borderRadius: 4,
    alignItems: 'center',
  },
  toggleButtonActive: {
    backgroundColor: '#ffffff',
    borderColor: '#ffffff',
  },
  toggleButtonText: {
    fontSize: 11,
    fontWeight: '700',
    color: '#888888',
    letterSpacing: 1,
  },
  toggleButtonTextActive: {
    color: '#000000',
  },
  summaryCard: {
    backgroundColor: '#1a1a1a',
    borderLeftWidth: 2,
    borderLeftColor: '#ffffff',
    padding: 16,
    borderRadius: 6,
    flexDirection: 'row',
    justifyContent: 'space-around',
    marginBottom: 24,
  },
  summaryItem: {
    alignItems: 'center',
  },
  summaryLabel: {
    fontSize: 11,
    color: '#888888',
    fontWeight: '600',
    letterSpacing: 1,
    marginBottom: 8,
  },
  summaryValue: {
    fontSize: 20,
    fontWeight: '700',
    color: '#ffffff',
  },
  divider: {
    width: 1,
    backgroundColor: '#333333',
  },
  section: {
    marginBottom: 24,
  },
  sectionTitle: {
    fontSize: 12,
    fontWeight: '700',
    color: '#888888',
    letterSpacing: 1,
    marginBottom: 12,
  },
  emptyText: {
    fontSize: 13,
    color: '#666666',
    textAlign: 'center',
    paddingVertical: 20,
  },
  daysList: {
    gap: 12,
  },
  dayItem: {
    backgroundColor: '#1a1a1a',
    padding: 12,
    borderRadius: 6,
    gap: 8,
  },
  dayInfo: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  dayDate: {
    fontSize: 13,
    fontWeight: '600',
    color: '#ffffff',
  },
  dayApps: {
    fontSize: 11,
    color: '#888888',
  },
  dayBar: {
    height: 6,
    backgroundColor: '#333333',
    borderRadius: 3,
    overflow: 'hidden',
  },
  dayBarFill: {
    height: '100%',
    backgroundColor: '#ffffff',
  },
  dayTime: {
    fontSize: 12,
    color: '#888888',
    fontWeight: '500',
  },
  appsList: {
    gap: 10,
  },
  appItem: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    paddingVertical: 10,
    borderBottomWidth: 1,
    borderBottomColor: '#1a1a1a',
  },
  appRank: {
    width: 32,
    height: 32,
    borderRadius: 16,
    backgroundColor: '#1a1a1a',
    justifyContent: 'center',
    alignItems: 'center',
  },
  appRankText: {
    fontSize: 12,
    fontWeight: '700',
    color: '#ffffff',
  },
  appName: {
    fontSize: 13,
    color: '#ffffff',
    fontWeight: '500',
  },
  trendCard: {
    backgroundColor: '#1a1a1a',
    padding: 16,
    borderRadius: 6,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 16,
    marginBottom: 24,
    borderLeftWidth: 2,
    borderLeftColor: '#ffffff',
  },
  trendIcon: {
    width: 56,
    height: 56,
    backgroundColor: '#000000',
    borderRadius: 8,
    justifyContent: 'center',
    alignItems: 'center',
  },
  trendInfo: {
    flex: 1,
  },
  trendLabel: {
    fontSize: 11,
    color: '#888888',
    fontWeight: '600',
    letterSpacing: 1,
    marginBottom: 6,
  },
  trendValue: {
    fontSize: 16,
    fontWeight: '700',
    color: '#ffffff',
  },
  insights: {
    gap: 12,
  },
  insight: {
    backgroundColor: '#1a1a1a',
    padding: 12,
    borderRadius: 6,
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  insightTitle: {
    fontSize: 12,
    color: '#888888',
    fontWeight: '600',
  },
  insightValue: {
    fontSize: 14,
    fontWeight: '700',
    color: '#ffffff',
  },
});
