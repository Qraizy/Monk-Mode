import { useState, useCallback, useEffect } from 'react';
import {
  View,
  StyleSheet,
  Text,
  ScrollView,
  TouchableOpacity,
  Modal,
  TextInput,
  ActivityIndicator,
} from 'react-native';
import { supabase } from '@/lib/supabase';
import { StrictModeSession } from '@/lib/types';
import { useFocusEffect } from '@react-navigation/native';
import { X, AlertTriangle, Lock } from 'lucide-react-native';
import { generateRandomCode } from '@/lib/utils';

interface DurationOption {
  label: string;
  days: number;
}

const DURATION_OPTIONS: DurationOption[] = [
  { label: '1 Day', days: 1 },
  { label: '3 Days', days: 3 },
  { label: '7 Days', days: 7 },
];

export default function StrictModeScreen() {
  const [activeSession, setActiveSession] = useState<StrictModeSession | null>(null);
  const [loading, setLoading] = useState(true);
  const [activationModal, setActivationModal] = useState(false);
  const [selectedDuration, setSelectedDuration] = useState(1);
  const [confirmationText, setConfirmationText] = useState('');
  const [timeRemaining, setTimeRemaining] = useState<string>('');

  const loadActiveSession = useCallback(async () => {
    try {
      setLoading(true);
      const { data } = await supabase
        .from('strict_mode_sessions')
        .select('*')
        .eq('is_active', true)
        .maybeSingle();

      setActiveSession(data);
    } catch (error) {
      console.error('Error loading strict mode session:', error);
    } finally {
      setLoading(false);
    }
  }, []);

  useFocusEffect(
    useCallback(() => {
      loadActiveSession();
    }, [loadActiveSession])
  );

  useEffect(() => {
    if (!activeSession) return;

    const interval = setInterval(() => {
      const now = new Date();
      const expires = new Date(activeSession.expires_at);
      const diff = expires.getTime() - now.getTime();

      if (diff <= 0) {
        setActiveSession(null);
        clearInterval(interval);
        return;
      }

      const days = Math.floor(diff / (1000 * 60 * 60 * 24));
      const hours = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
      const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60));

      if (days > 0) {
        setTimeRemaining(`${days}d ${hours}h remaining`);
      } else if (hours > 0) {
        setTimeRemaining(`${hours}h ${minutes}m remaining`);
      } else {
        setTimeRemaining(`${minutes}m remaining`);
      }
    }, 1000);

    return () => clearInterval(interval);
  }, [activeSession]);

  const handleActivateStrictMode = async () => {
    const requiredText = 'Discipline over dopamine.';

    if (confirmationText.trim() !== requiredText) {
      alert('You must type the exact phrase to activate Strict Mode');
      return;
    }

    try {
      const now = new Date();
      const expiresAt = new Date(now.getTime() + selectedDuration * 24 * 60 * 60 * 1000);

      const { data, error } = await supabase
        .from('strict_mode_sessions')
        .insert([
          {
            duration_days: selectedDuration,
            expires_at: expiresAt.toISOString(),
            is_active: true,
            blocked_apps: [],
          },
        ])
        .select()
        .single();

      if (error) throw error;

      setActiveSession(data);
      setActivationModal(false);
      setConfirmationText('');
      setSelectedDuration(1);
    } catch (error) {
      console.error('Error activating strict mode:', error);
      alert('Error activating Strict Mode');
    }
  };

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
          <Text style={styles.title}>STRICT MODE</Text>
          <Text style={styles.subtitle}>Unbreakable app limits</Text>
        </View>

        {activeSession ? (
          <View style={styles.activeSession}>
            <View style={styles.activeHeader}>
              <Lock size={20} color="#ffffff" strokeWidth={2} />
              <Text style={styles.activeTitleText}>MODE ACTIVE</Text>
            </View>

            <View style={styles.sessionInfo}>
              <View style={styles.infoRow}>
                <Text style={styles.infoLabel}>Duration</Text>
                <Text style={styles.infoValue}>{activeSession.duration_days} days</Text>
              </View>

              <View style={styles.infoRow}>
                <Text style={styles.infoLabel}>Time Remaining</Text>
                <Text style={styles.infoValue}>{timeRemaining}</Text>
              </View>

              <View style={styles.infoRow}>
                <Text style={styles.infoLabel}>Uninstall Attempts</Text>
                <Text style={styles.infoValue}>{activeSession.uninstall_attempts}</Text>
              </View>
            </View>

            <View style={styles.rulesBox}>
              <Text style={styles.rulesTitle}>ACTIVE RESTRICTIONS</Text>
              <View style={styles.rulesList}>
                <Text style={styles.rule}>• No overrides available</Text>
                <Text style={styles.rule}>• Apps close instantly when limit reached</Text>
                <Text style={styles.rule}>• Cannot edit limits during session</Text>
                <Text style={styles.rule}>• Cannot disable without completing duration</Text>
              </View>
            </View>
          </View>
        ) : (
          <View style={styles.inactiveState}>
            <AlertTriangle size={40} color="#888888" strokeWidth={1.5} />
            <Text style={styles.inactiveTitle}>STRICT MODE INACTIVE</Text>
            <Text style={styles.inactiveText}>
              When activated, you cannot bypass app limits. No overrides. No exceptions.
            </Text>

            <TouchableOpacity
              style={styles.activateButton}
              onPress={() => setActivationModal(true)}
            >
              <Text style={styles.activateButtonText}>ACTIVATE STRICT MODE</Text>
            </TouchableOpacity>
          </View>
        )}

        <View style={styles.infoSection}>
          <Text style={styles.infoTitle}>HOW IT WORKS</Text>
          <View style={styles.infoBox}>
            <Text style={styles.infoPoint}>
              <Text style={styles.infoBold}>1. Choose Duration</Text> {'\n'}Select 1, 3, 7 days or
              custom period
            </Text>
            <Text style={styles.infoPoint}>
              <Text style={styles.infoBold}>2. Confirm Commitment</Text> {'\n'}Type required phrase
              to activate
            </Text>
            <Text style={styles.infoPoint}>
              <Text style={styles.infoBold}>3. No Escaping</Text> {'\n'}Limited apps block instantly,
              no options
            </Text>
            <Text style={styles.infoPoint}>
              <Text style={styles.infoBold}>4. Wait It Out</Text> {'\n'}Cannot disable until
              duration ends
            </Text>
          </View>
        </View>
      </ScrollView>

      <Modal visible={activationModal} transparent animationType="slide">
        <View style={styles.modalOverlay}>
          <View style={styles.modal}>
            <View style={styles.modalHeader}>
              <Text style={styles.modalTitle}>ACTIVATE STRICT MODE</Text>
              <TouchableOpacity onPress={() => setActivationModal(false)}>
                <X size={24} color="#ffffff" strokeWidth={2} />
              </TouchableOpacity>
            </View>

            <View style={styles.modalContent}>
              <Text style={styles.warningText}>WARNING: THIS CANNOT BE UNDONE</Text>

              <View style={styles.formSection}>
                <Text style={styles.label}>SELECT DURATION</Text>
                <View style={styles.durationButtons}>
                  {DURATION_OPTIONS.map((option) => (
                    <TouchableOpacity
                      key={option.days}
                      style={[
                        styles.durationButton,
                        selectedDuration === option.days && styles.durationButtonActive,
                      ]}
                      onPress={() => setSelectedDuration(option.days)}
                    >
                      <Text
                        style={[
                          styles.durationButtonText,
                          selectedDuration === option.days && styles.durationButtonTextActive,
                        ]}
                      >
                        {option.label}
                      </Text>
                    </TouchableOpacity>
                  ))}
                </View>
              </View>

              <View style={styles.formSection}>
                <Text style={styles.label}>TYPE TO CONFIRM</Text>
                <Text style={styles.confirmationPhrase}>Discipline over dopamine.</Text>
                <TextInput
                  style={styles.confirmationInput}
                  placeholder="Type the phrase above..."
                  placeholderTextColor="#555555"
                  value={confirmationText}
                  onChangeText={setConfirmationText}
                />
              </View>

              <TouchableOpacity
                style={[
                  styles.confirmButton,
                  confirmationText !== 'Discipline over dopamine.' && styles.confirmButtonDisabled,
                ]}
                onPress={handleActivateStrictMode}
                disabled={confirmationText !== 'Discipline over dopamine.'}
              >
                <Text style={styles.confirmButtonText}>CONFIRM ACTIVATION</Text>
              </TouchableOpacity>

              <TouchableOpacity onPress={() => setActivationModal(false)}>
                <Text style={styles.cancelText}>Cancel</Text>
              </TouchableOpacity>
            </View>
          </View>
        </View>
      </Modal>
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
  activeSession: {
    backgroundColor: '#1a1a1a',
    borderLeftWidth: 3,
    borderLeftColor: '#ffffff',
    padding: 16,
    borderRadius: 6,
    marginBottom: 24,
  },
  activeHeader: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
    marginBottom: 16,
  },
  activeTitleText: {
    fontSize: 13,
    fontWeight: '700',
    color: '#ffffff',
    letterSpacing: 2,
  },
  sessionInfo: {
    marginBottom: 16,
    gap: 12,
  },
  infoRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingBottom: 10,
    borderBottomWidth: 1,
    borderBottomColor: '#333333',
  },
  infoLabel: {
    fontSize: 12,
    color: '#888888',
    fontWeight: '600',
    letterSpacing: 1,
  },
  infoValue: {
    fontSize: 13,
    fontWeight: '700',
    color: '#ffffff',
  },
  rulesBox: {
    backgroundColor: '#000000',
    padding: 12,
    borderRadius: 4,
    marginTop: 16,
  },
  rulesTitle: {
    fontSize: 11,
    fontWeight: '700',
    color: '#888888',
    letterSpacing: 1,
    marginBottom: 8,
  },
  rulesList: {
    gap: 6,
  },
  rule: {
    fontSize: 12,
    color: '#999999',
    lineHeight: 18,
  },
  inactiveState: {
    alignItems: 'center',
    justifyContent: 'center',
    paddingVertical: 40,
    marginBottom: 24,
  },
  inactiveTitle: {
    fontSize: 16,
    fontWeight: '700',
    color: '#ffffff',
    marginTop: 16,
    marginBottom: 8,
    letterSpacing: 1,
  },
  inactiveText: {
    fontSize: 13,
    color: '#888888',
    textAlign: 'center',
    marginBottom: 24,
    lineHeight: 20,
  },
  activateButton: {
    backgroundColor: '#ffffff',
    paddingHorizontal: 24,
    paddingVertical: 12,
    borderRadius: 6,
  },
  activateButtonText: {
    fontSize: 13,
    fontWeight: '700',
    color: '#000000',
    letterSpacing: 1,
  },
  infoSection: {
    marginTop: 16,
  },
  infoTitle: {
    fontSize: 12,
    fontWeight: '700',
    color: '#888888',
    letterSpacing: 1,
    marginBottom: 12,
  },
  infoBox: {
    gap: 12,
  },
  infoPoint: {
    fontSize: 12,
    color: '#aaaaaa',
    lineHeight: 20,
    paddingVertical: 8,
    borderBottomWidth: 1,
    borderBottomColor: '#1a1a1a',
  },
  infoBold: {
    fontWeight: '700',
    color: '#ffffff',
  },
  modalOverlay: {
    flex: 1,
    backgroundColor: 'rgba(0, 0, 0, 0.9)',
    justifyContent: 'flex-end',
  },
  modal: {
    backgroundColor: '#1a1a1a',
    borderTopLeftRadius: 12,
    borderTopRightRadius: 12,
    padding: 24,
    paddingBottom: 32,
  },
  modalHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 24,
  },
  modalTitle: {
    fontSize: 16,
    fontWeight: '700',
    color: '#ffffff',
    letterSpacing: 2,
  },
  modalContent: {
    gap: 20,
  },
  warningText: {
    fontSize: 12,
    fontWeight: '700',
    color: '#ffffff',
    backgroundColor: '#000000',
    padding: 12,
    borderRadius: 4,
    letterSpacing: 1,
    textAlign: 'center',
  },
  formSection: {
    gap: 8,
  },
  label: {
    fontSize: 11,
    fontWeight: '700',
    color: '#888888',
    letterSpacing: 1,
  },
  durationButtons: {
    flexDirection: 'row',
    gap: 8,
  },
  durationButton: {
    flex: 1,
    paddingVertical: 10,
    borderWidth: 1,
    borderColor: '#333333',
    borderRadius: 4,
    alignItems: 'center',
  },
  durationButtonActive: {
    backgroundColor: '#ffffff',
    borderColor: '#ffffff',
  },
  durationButtonText: {
    fontSize: 12,
    fontWeight: '700',
    color: '#888888',
  },
  durationButtonTextActive: {
    color: '#000000',
  },
  confirmationPhrase: {
    fontSize: 12,
    fontWeight: '700',
    color: '#ffffff',
    fontFamily: 'monospace',
    marginBottom: 8,
    padding: 10,
    backgroundColor: '#000000',
    borderRadius: 4,
  },
  confirmationInput: {
    backgroundColor: '#000000',
    borderWidth: 1,
    borderColor: '#333333',
    borderRadius: 4,
    padding: 12,
    color: '#ffffff',
    fontSize: 13,
  },
  confirmButton: {
    backgroundColor: '#ffffff',
    paddingVertical: 12,
    borderRadius: 4,
    alignItems: 'center',
  },
  confirmButtonDisabled: {
    backgroundColor: '#333333',
  },
  confirmButtonText: {
    fontSize: 13,
    fontWeight: '700',
    color: '#000000',
    letterSpacing: 1,
  },
  cancelText: {
    fontSize: 12,
    color: '#888888',
    textAlign: 'center',
    marginTop: 8,
  },
});
