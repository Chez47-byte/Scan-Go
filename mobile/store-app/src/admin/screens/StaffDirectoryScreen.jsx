import { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Pressable, ScrollView, Text, TextInput, View } from 'react-native';
import { createStaffProfile, deleteStaffProfile, listStaffProfiles, updateStaffProfile } from '../../shared/api/staffDirectory';
import { Card, PrimaryButton, Title, colors, styles } from '../../shared/utils/ui';

const emptyProfile = { name: '', store: '', position: '', status: 'Active' };

export default function StaffDirectoryScreen() {
  const client = useQueryClient();
  const directory = useQuery({ queryKey: ['staff-directory'], queryFn: listStaffProfiles });
  const [search, setSearch] = useState('');
  const [filter, setFilter] = useState('All');
  const [form, setForm] = useState(null);
  const [editing, setEditing] = useState(null);
  const [deleting, setDeleting] = useState(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const staff = directory.data ?? [];
  const visible = staff.filter((person) => (filter === 'All' || person.status === filter) &&
    [person.name, person.store, person.position].some((value) =>
      value.toLowerCase().includes(search.trim().toLowerCase())));

  const openForm = (person = null) => {
    setEditing(person?.id ?? null);
    setForm(person ? { name: person.name, store: person.store, position: person.position, status: person.status } : { ...emptyProfile });
    setDeleting(null);
    setError('');
  };

  const save = async () => {
    if (busy) return;
    const profile = { ...form, name: form.name.trim(), store: form.store.trim(), position: form.position.trim() };
    if (!profile.name || !profile.store || !profile.position) {
      setError('Enter a name, store and position.');
      return;
    }
    setBusy(true);
    setError('');
    try {
      if (editing) await updateStaffProfile(editing, profile);
      else await createStaffProfile(profile);
      await client.invalidateQueries({ queryKey: ['staff-directory'] });
      setForm(null);
    } catch (ex) {
      setError(ex.response?.data?.message || 'Could not save the staff profile.');
    } finally {
      setBusy(false);
    }
  };

  const remove = async (id) => {
    if (busy) return;
    setBusy(true);
    setError('');
    try {
      await deleteStaffProfile(id);
      await client.invalidateQueries({ queryKey: ['staff-directory'] });
      setDeleting(null);
    } catch (ex) {
      setError(ex.response?.data?.message || 'Could not delete the staff profile.');
    } finally {
      setBusy(false);
    }
  };

  return (
    <ScrollView style={{ flex: 1, backgroundColor: colors.bg }} contentContainerStyle={{ padding: 20 }}>
      <Title>Staff directory</Title>
      <Text style={{ color: colors.muted, marginBottom: 18 }}>Manage store staff profiles and assignments.</Text>
      <View style={{ flexDirection: 'row', gap: 10 }}>
        <DirectoryMetric label="Total staff" value={staff.length} />
        <DirectoryMetric label="Active" value={staff.filter((p) => p.status === 'Active').length} />
        <DirectoryMetric label="Inactive" value={staff.filter((p) => p.status === 'Inactive').length} />
      </View>
      {form ? (
        <Card>
          <Title>{editing ? 'Edit staff profile' : 'New staff profile'}</Title>
          {[['name', 'Full name'], ['store', 'Store'], ['position', 'Position']].map(([key, label]) => (
            <View key={key}>
              <Text style={styles.label}>{label}</Text>
              <TextInput style={styles.input} value={form[key]} onChangeText={(value) => setForm((f) => ({ ...f, [key]: value }))} />
            </View>
          ))}
          <View style={{ flexDirection: 'row', gap: 8, marginBottom: 14 }}>
            {['Active', 'Inactive'].map((status) => (
              <Pressable key={status} onPress={() => setForm((f) => ({ ...f, status }))}
                style={{ padding: 10, borderRadius: 8, backgroundColor: form.status === status ? colors.primary : colors.bg }}>
                <Text style={{ color: form.status === status ? '#fff' : colors.text }}>{status}</Text>
              </Pressable>
            ))}
          </View>
          <PrimaryButton title={busy ? 'Saving…' : 'Save profile'} onPress={save} disabled={busy} />
          <Text onPress={() => { setForm(null); setError(''); }} style={{ color: colors.primary, paddingTop: 12 }}>Cancel</Text>
        </Card>
      ) : <PrimaryButton title="Add staff profile" onPress={() => openForm()} />}
      {!!error && <Text style={{ color: colors.danger, marginVertical: 12 }}>{error}</Text>}
      <View style={{ height: 16 }} />
      <TextInput placeholder="Search name, store or position" value={search} onChangeText={setSearch} style={styles.input} />
      <View style={{ flexDirection: 'row', gap: 8, marginBottom: 16 }}>
        {['All', 'Active', 'Inactive'].map((option) => (
          <Pressable key={option} onPress={() => setFilter(option)}
            style={{ backgroundColor: filter === option ? colors.primary : colors.panel, borderRadius: 8, padding: 10 }}>
            <Text style={{ color: filter === option ? '#fff' : colors.text }}>{option}</Text>
          </Pressable>
        ))}
      </View>
      {directory.isLoading && <Text>Loading staff…</Text>}
      {directory.isError && <Card><Text>Unable to load staff profiles.</Text><Text onPress={() => directory.refetch()} style={{ color: colors.primary }}>Retry</Text></Card>}
      {!directory.isLoading && !directory.isError && !visible.length && <Card><Text>No matching staff profiles.</Text></Card>}
      {visible.map((person) => (
        <Card key={person.id}>
          <Text style={{ color: colors.text, fontSize: 18, fontWeight: '800' }}>{person.name}</Text>
          <Text style={{ color: colors.muted }}>{person.position} · {person.store}</Text>
          <Text style={{ color: person.status === 'Active' ? colors.success : colors.muted }}>{person.status}</Text>
          <View style={{ flexDirection: 'row', gap: 18, marginTop: 12 }}>
            <Text style={{ color: colors.primary }} onPress={() => openForm(person)}>Edit</Text>
            <Text style={{ color: colors.danger }} onPress={() => { setDeleting(person.id); setError(''); }}>Delete profile</Text>
          </View>
          {deleting === person.id && (
            <View style={{ marginTop: 12 }}>
              <Text>Delete this staff profile?</Text>
              <View style={{ flexDirection: 'row', gap: 18, marginTop: 8 }}>
                <Text onPress={() => remove(person.id)} style={{ color: colors.danger }}>Confirm delete</Text>
                <Text onPress={() => setDeleting(null)} style={{ color: colors.primary }}>Cancel</Text>
              </View>
            </View>
          )}
        </Card>
      ))}
    </ScrollView>
  );
}

function DirectoryMetric({ label, value }) {
  return <Card style={{ flex: 1 }}><Text style={{ fontSize: 22, fontWeight: '800' }}>{value}</Text><Text style={{ color: colors.muted }}>{label}</Text></Card>;
}

