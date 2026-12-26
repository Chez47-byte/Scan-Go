import { useState } from 'react';
import { Pressable, ScrollView, Text, TextInput, View } from 'react-native';
import { Card, Title, colors, styles } from '../utils/ui';

// Preview data only. The directory starts empty until staff details are supplied.
const previewStaff = [
  { id: 'preview-1', name: 'Aarav Sharma', store: 'Store 01', position: 'Inventory associate', status: 'Active' },
  { id: 'preview-2', name: 'Meera Patel', store: 'Store 01', position: 'Floor associate', status: 'Active' },
  { id: 'preview-3', name: 'Kabir Rao', store: 'Store 02', position: 'Inventory associate', status: 'Inactive' }
];

export default function StaffDirectoryScreen() {
  const [preview, setPreview] = useState(false);
  const [search, setSearch] = useState('');
  const [filter, setFilter] = useState('All');
  const staff = preview ? previewStaff : [];
  const visible = staff.filter((person) =>
    (filter === 'All' || person.status === filter) &&
    [person.name, person.store, person.position].some((value) =>
      value.toLowerCase().includes(search.trim().toLowerCase())));

  return (
    <ScrollView style={{ flex: 1, backgroundColor: colors.bg }} contentContainerStyle={{ padding: 20 }}>
      <Title>Staff directory</Title>
      <Text style={{ color: colors.muted, marginBottom: 18 }}>
        View store staff, assignments and current status.
      </Text>
      <View style={{ flexDirection: 'row', gap: 10 }}>
        <DirectoryMetric label="Total staff" value={staff.length} />
        <DirectoryMetric label="Active" value={staff.filter((person) => person.status === 'Active').length} />
        <DirectoryMetric label="Inactive" value={staff.filter((person) => person.status === 'Inactive').length} />
      </View>
      <Card>
        <Pressable onPress={() => { setPreview(!preview); setSearch(''); setFilter('All'); }}>
          <Text style={{ color: colors.primary, fontWeight: '700' }}>
            {preview ? 'Hide sample staff' : 'Preview with sample staff'}
          </Text>
        </Pressable>
        {preview && <Text style={{ color: colors.muted, marginTop: 6 }}>Fictional entries for layout preview.</Text>}
      </Card>
      <TextInput placeholder="Search name, store or position" value={search} onChangeText={setSearch} style={styles.input} />
      <View style={{ flexDirection: 'row', gap: 8, marginBottom: 16 }}>
        {['All', 'Active', 'Inactive'].map((option) => (
          <Pressable key={option} onPress={() => setFilter(option)}
            style={{ backgroundColor: filter === option ? colors.primary : colors.panel, borderRadius: 8, padding: 10 }}>
            <Text style={{ color: filter === option ? '#fff' : colors.text, fontWeight: '700' }}>{option}</Text>
          </Pressable>
        ))}
      </View>
      {!visible.length && (
        <Card>
          <Text style={{ color: colors.text, fontWeight: '700' }}>No staff to display</Text>
          <Text style={{ color: colors.muted, marginTop: 6 }}>
            {preview ? 'Try a different search or filter.' : 'The directory is ready for staff details when they are available.'}
          </Text>
        </Card>
      )}
      {visible.map((person) => (
        <Card key={person.id}>
          <View style={{ flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', gap: 8 }}>
            <Text style={{ color: colors.text, fontSize: 18, fontWeight: '800', flex: 1 }}>{person.name}</Text>
            <Text style={{ color: person.status === 'Active' ? colors.success : colors.muted, fontWeight: '700' }}>
              {person.status}
            </Text>
          </View>
          <Text style={{ color: colors.muted, marginTop: 6 }}>{person.position}</Text>
          <Text style={{ color: colors.muted }}>Store · {person.store}</Text>
        </Card>
      ))}
    </ScrollView>
  );
}

function DirectoryMetric({ label, value }) {
  return (
    <Card style={{ flex: 1 }}>
      <Text style={{ color: colors.text, fontSize: 22, fontWeight: '800' }}>{value}</Text>
      <Text style={{ color: colors.muted }}>{label}</Text>
    </Card>
  );
}
