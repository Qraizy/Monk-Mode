import { useState, useEffect } from 'react';
import {
  View,
  StyleSheet,
  Text,
  ScrollView,
  TouchableOpacity,
  ActivityIndicator,
  Dimensions,
} from 'react-native';
import { supabase } from '@/lib/supabase';
import { getTodayDate, formatMinutes, getMostUsedApps } from '@/lib/utils';
import { useFocusEffect } from '@react-navigation/native';
import { useCallback } from 'react';
import { Clock, AlertCircle } from 'lucide-react-native';
import ReflectionModal from '@/components/ReflectionModal';

interface DailyData {
  screenTime: number;
  appCount: number;
  overrides: number;
  topApps: string[];
  strictActive: boolean;
}

export default function HomeScreen() {
  const [data, setData] = useState<DailyData>({
    screenTime: 0,
    appCount: 0,
    overrides: 0,
    topApps: [],
    strictActive: false,
  });
  const [loading, setLoading] = useState(true);
  const [reflectionDone, setReflectionDone] = useState(false);
  const [showReflection, setShowReflection] = useState(false);

  const loadData = useCallback(async () => {
    try {
      setLoading(true);
      const today = getTodayDate();

      const { data: usageLogs } = await supabase
        .from('usage_logs')
        .select('*')
        .eq('date', today);

      const { data: overrideData } = await supabase
        .from('overrides')
        .select('*')
        .eq('date', today);

      const { data: strictSessions } = await supabase
        .from('strict_mode_sessions')
        .select('*')
        .eq('is_active', true);

      const { data: reflection } = await supabase
        .from('daily_reflections')
        .select('*')
        .eq('reflection_date', today)
        .maybeSingle();

      const screenTime = usageLogs
        ? Math.round(usageLogs.reduce((sum, log) => sum + log.seconds_used, 0) / 60)
        : 0;

      const topApps = usageLogs ? getMostUsedApps(usageLogs, 3) : [];

      setData({
        screenTime,
        appCount: usageLogs?.length || 0,
        overrides: overrideData?.length || 0,
        topApps,
        strictActive: (strictSessions?.length || 0) > 0,
      });

      setReflectionDone(!!reflection?.reflection_answer);
    } catch (error) {
      console.error('Error loading home data:', error);
    } finally {
      setLoading(false);
    }
  }, []);

  useFocusEffect(
    useCallback(() => {
      loadData();
    }, [loadData])
  );

  if (loading) {
    return (
      <View style={styles.container}>
        <ActivityIndicator size="large" color="#ffffff" />
      </View>
    );
  }

  return (
    <ScrollView style={styles.container} contentContainerStyle={styles.content}>
      <View style={styles.header}>
        <Text style={styles.title}>MONK MODE</Text>
        {data.strictActive && (
          <View style={styles.strictBadge}>
            <AlertCircle size={16} color="#ffffff" strokeWidth={2} />
            <Text style={styles.strictText}>STRICT MODE ACTIVE</Text>
          </View>
        )}
      </View>

      <View style={styles.statsGrid}>
        <View style={styles.stat}>
          <Text style={styles.statLabel}>TODAY'S SCREEN TIME</Text>
          <Text style={styles.statValue}>{formatMinutes(data.screenTime)}</Text>
        </View>

        <View style={styles.stat}>
          <Text style={styles.statLabel}>APPS USED</Text>
          <Text style={styles.statValue}>{data.appCount}</Text>
        </View>

        <View style={styles.stat}>
          <Text style={styles.statLabel}>OVERRIDES</Text>
          <Text style={styles.statValue}>{data.overrides}</Text>
        </View>

        <View style={styles.stat}>
          <Text style={styles.statLabel}>MOST USED</Text>
          <Text style={styles.statValue}>
            {data.topApps.length > 0 ? data.topApps[0] : '-'}
          </Text>
        </View>
      </View>

      {data.topApps.length > 0 && (
        <View style={styles.section}>
          <Text style={styles.sectionTitle}>TOP APPS TODAY</Text>
          {data.topApps.map((app, idx) => (
            <View key={idx} style={styles.appItem}>
              <Text style={styles.appName}>{app}</Text>
              <Clock size={16} color="#666666" strokeWidth={1.5} />
            </View>
          ))}
        </View>
      )}

      {!reflectionDone && (
        <TouchableOpacity
          style={styles.reflectionButton}
          onPress={() => setShowReflection(true)}
        >
          <Text style={styles.reflectionText}>DAILY REFLECTION</Text>
          <Text style={styles.reflectionSubtext}>Did your usage align with your goals?</Text>
        </TouchableOpacity>
      )}

      <View style={styles.footer}>
        <Text style={styles.footerText}>
          {data.strictActive
            ? 'Strict Mode is active. No overrides available.'
            : 'Normal Mode. Overrides available.'}
        </Text>
      </View>

      <ReflectionModal
        visible={showReflection}
        screenTimeMinutes={data.screenTime}
        topApps={data.topApps}
        overrideCount={data.overrides}
        onClose={() => {
          setShowReflection(false);
          loadData();
        }}
      />
    </ScrollView>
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
    marginBottom: 32,
    marginTop: 16,
  },
  title: {
    fontSize: 28,
    fontWeight: '700',
    color: '#ffffff',
    letterSpacing: 3,
    marginBottom: 12,
  },
  strictBadge: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#1a1a1a',
    paddingHorizontal: 12,
    paddingVertical: 8,
    borderRadius: 4,
    alignSelf: 'flex-start',
    gap: 8,
  },
  strictText: {
    fontSize: 12,
    color: '#ffffff',
    fontWeight: '600',
    letterSpacing: 1,
  },
  statsGrid: {
    marginBottom: 32,
    gap: 12,
  },
  stat: {
    backgroundColor: '#1a1a1a',
    padding: 16,
    borderRadius: 6,
    borderLeftWidth: 2,
    borderLeftColor: '#ffffff',
  },
  statLabel: {
    fontSize: 11,
    color: '#888888',
    fontWeight: '600',
    letterSpacing: 1,
    marginBottom: 8,
  },
  statValue: {
    fontSize: 24,
    fontWeight: '700',
    color: '#ffffff',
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
  appItem: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingVertical: 12,
    borderBottomWidth: 1,
    borderBottomColor: '#1a1a1a',
  },
  appName: {
    fontSize: 14,
    color: '#ffffff',
    fontWeight: '500',
  },
  reflectionButton: {
    backgroundColor: '#1a1a1a',
    padding: 16,
    borderRadius: 6,
    marginBottom: 24,
    borderWidth: 1,
    borderColor: '#333333',
  },
  reflectionText: {
    fontSize: 13,
    fontWeight: '700',
    color: '#ffffff',
    letterSpacing: 1,
    marginBottom: 6,
  },
  reflectionSubtext: {
    fontSize: 12,
    color: '#888888',
  },
  footer: {
    paddingTop: 16,
    borderTopWidth: 1,
    borderTopColor: '#1a1a1a',
  },
  footerText: {
    fontSize: 12,
    color: '#666666',
    fontStyle: 'italic',
  },
});
