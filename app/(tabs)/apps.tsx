import { useState, useCallback } from 'react';
import {
  View,
  StyleSheet,
  Text,
  ScrollView,
  TouchableOpacity,
  TextInput,
  Modal,
  ActivityIndicator,
  FlatList,
} from 'react-native';
import { supabase } from '@/lib/supabase';
import { App as AppType } from '@/lib/types';
import { useFocusEffect } from '@react-navigation/native';
import { Plus, X, Edit2 } from 'lucide-react-native';

export default function AppsScreen() {
  const [apps, setApps] = useState<AppType[]>([]);
  const [loading, setLoading] = useState(true);
  const [modalVisible, setModalVisible] = useState(false);
  const [editingApp, setEditingApp] = useState<AppType | null>(null);
  const [formData, setFormData] = useState({
    appName: '',
    packageName: '',
    dailyLimitMinutes: '60',
  });

  const loadApps = useCallback(async () => {
    try {
      setLoading(true);
      const { data, error } = await supabase.from('apps').select('*');
      if (error) throw error;
      setApps(data || []);
    } catch (error) {
      console.error('Error loading apps:', error);
    } finally {
      setLoading(false);
    }
  }, []);

  useFocusEffect(
    useCallback(() => {
      loadApps();
    }, [loadApps])
  );

  const handleAddApp = async () => {
    if (!formData.appName.trim() || !formData.packageName.trim()) {
      alert('Please fill in all fields');
      return;
    }

    try {
      if (editingApp) {
        const { error } = await supabase
          .from('apps')
          .update({
            app_name: formData.appName,
            package_name: formData.packageName,
            daily_limit_minutes: parseInt(formData.dailyLimitMinutes),
          })
          .eq('id', editingApp.id);

        if (error) throw error;
      } else {
        const { error } = await supabase.from('apps').insert([
          {
            app_name: formData.appName,
            package_name: formData.packageName,
            daily_limit_minutes: parseInt(formData.dailyLimitMinutes),
          },
        ]);

        if (error) throw error;
      }

      setFormData({ appName: '', packageName: '', dailyLimitMinutes: '60' });
      setEditingApp(null);
      setModalVisible(false);
      loadApps();
    } catch (error) {
      console.error('Error saving app:', error);
      alert('Error saving app');
    }
  };

  const handleDeleteApp = async (id: string) => {
    try {
      const { error } = await supabase.from('apps').delete().eq('id', id);
      if (error) throw error;
      loadApps();
    } catch (error) {
      console.error('Error deleting app:', error);
    }
  };

  const handleEditApp = (app: AppType) => {
    setEditingApp(app);
    setFormData({
      appName: app.app_name,
      packageName: app.package_name,
      dailyLimitMinutes: app.daily_limit_minutes.toString(),
    });
    setModalVisible(true);
  };

  const handleCloseModal = () => {
    setModalVisible(false);
    setEditingApp(null);
    setFormData({ appName: '', packageName: '', dailyLimitMinutes: '60' });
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
          <Text style={styles.title}>TRACK APPS</Text>
          <Text style={styles.subtitle}>Select apps to monitor and set daily limits</Text>
        </View>

        {apps.length === 0 ? (
          <View style={styles.emptyState}>
            <Text style={styles.emptyText}>No apps added yet</Text>
            <Text style={styles.emptySubtext}>Add apps to start tracking</Text>
          </View>
        ) : (
          <View style={styles.appsList}>
            {apps.map((app) => (
              <View key={app.id} style={styles.appCard}>
                <View style={styles.appInfo}>
                  <Text style={styles.appName}>{app.app_name}</Text>
                  <Text style={styles.packageName}>{app.package_name}</Text>
                  <Text style={styles.limit}>{app.daily_limit_minutes}m / day</Text>
                </View>
                <View style={styles.actions}>
                  <TouchableOpacity
                    onPress={() => handleEditApp(app)}
                    style={styles.actionButton}
                  >
                    <Edit2 size={18} color="#888888" strokeWidth={1.5} />
                  </TouchableOpacity>
                  <TouchableOpacity
                    onPress={() => handleDeleteApp(app.id)}
                    style={styles.actionButton}
                  >
                    <X size={18} color="#666666" strokeWidth={1.5} />
                  </TouchableOpacity>
                </View>
              </View>
            ))}
          </View>
        )}
      </ScrollView>

      <TouchableOpacity
        style={styles.addButton}
        onPress={() => {
          setEditingApp(null);
          setFormData({ appName: '', packageName: '', dailyLimitMinutes: '60' });
          setModalVisible(true);
        }}
      >
        <Plus size={24} color="#000000" strokeWidth={2} />
      </TouchableOpacity>

      <Modal visible={modalVisible} transparent animationType="slide">
        <View style={styles.modalOverlay}>
          <View style={styles.modal}>
            <View style={styles.modalHeader}>
              <Text style={styles.modalTitle}>{editingApp ? 'EDIT APP' : 'ADD APP'}</Text>
              <TouchableOpacity onPress={handleCloseModal}>
                <X size={24} color="#ffffff" strokeWidth={2} />
              </TouchableOpacity>
            </View>

            <View style={styles.form}>
              <View style={styles.formGroup}>
                <Text style={styles.label}>APP NAME</Text>
                <TextInput
                  style={styles.input}
                  placeholder="Instagram"
                  placeholderTextColor="#555555"
                  value={formData.appName}
                  onChangeText={(text) => setFormData({ ...formData, appName: text })}
                />
              </View>

              <View style={styles.formGroup}>
                <Text style={styles.label}>PACKAGE NAME</Text>
                <TextInput
                  style={styles.input}
                  placeholder="com.instagram.android"
                  placeholderTextColor="#555555"
                  value={formData.packageName}
                  onChangeText={(text) => setFormData({ ...formData, packageName: text })}
                />
              </View>

              <View style={styles.formGroup}>
                <Text style={styles.label}>DAILY LIMIT (MINUTES)</Text>
                <TextInput
                  style={styles.input}
                  placeholder="60"
                  placeholderTextColor="#555555"
                  keyboardType="numeric"
                  value={formData.dailyLimitMinutes}
                  onChangeText={(text) =>
                    setFormData({ ...formData, dailyLimitMinutes: text })
                  }
                />
              </View>

              <TouchableOpacity style={styles.submitButton} onPress={handleAddApp}>
                <Text style={styles.submitButtonText}>
                  {editingApp ? 'SAVE' : 'ADD APP'}
                </Text>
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
    paddingBottom: 80,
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
  emptyState: {
    alignItems: 'center',
    justifyContent: 'center',
    paddingVertical: 60,
  },
  emptyText: {
    fontSize: 14,
    color: '#ffffff',
    fontWeight: '600',
    marginBottom: 8,
  },
  emptySubtext: {
    fontSize: 12,
    color: '#666666',
  },
  appsList: {
    gap: 12,
  },
  appCard: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    backgroundColor: '#1a1a1a',
    padding: 16,
    borderRadius: 6,
    borderLeftWidth: 2,
    borderLeftColor: '#ffffff',
  },
  appInfo: {
    flex: 1,
  },
  appName: {
    fontSize: 14,
    fontWeight: '700',
    color: '#ffffff',
    marginBottom: 4,
  },
  packageName: {
    fontSize: 11,
    color: '#888888',
    marginBottom: 6,
    fontFamily: 'monospace',
  },
  limit: {
    fontSize: 12,
    color: '#666666',
    fontWeight: '500',
  },
  actions: {
    flexDirection: 'row',
    gap: 8,
  },
  actionButton: {
    padding: 8,
  },
  addButton: {
    position: 'absolute',
    bottom: 24,
    right: 24,
    width: 56,
    height: 56,
    borderRadius: 28,
    backgroundColor: '#ffffff',
    justifyContent: 'center',
    alignItems: 'center',
    elevation: 8,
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
  form: {
    gap: 16,
  },
  formGroup: {
    gap: 8,
  },
  label: {
    fontSize: 11,
    fontWeight: '700',
    color: '#888888',
    letterSpacing: 1,
  },
  input: {
    backgroundColor: '#000000',
    borderWidth: 1,
    borderColor: '#333333',
    borderRadius: 6,
    padding: 12,
    color: '#ffffff',
    fontSize: 14,
  },
  submitButton: {
    backgroundColor: '#ffffff',
    padding: 14,
    borderRadius: 6,
    alignItems: 'center',
    marginTop: 8,
  },
  submitButtonText: {
    fontSize: 13,
    fontWeight: '700',
    color: '#000000',
    letterSpacing: 1,
  },
});
