import { useQuery } from '@tanstack/react-query';
import { FlatList, Text, View } from 'react-native';
import { history } from '../api/billing';
export default function HistoryScreen() { const { data } = useQuery({ queryKey: ['history'], queryFn: history }); return <View style={{ flex: 1, padding: 16 }}><FlatList data={data?.content ?? []} renderItem={({ item }) => <Text>{item.shortOrderId} - {item.storeName}</Text>} /></View>; }

