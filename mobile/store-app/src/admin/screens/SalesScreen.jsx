import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { FlatList, Text, View } from 'react-native';
import { getSalesBills, getSalesSummary } from '../../shared/api/billing';
import { inr } from '../../shared/utils/formatters';
import { Card, PrimaryButton, Screen, Title, colors } from '../../shared/utils/ui';

export default function SalesScreen() {
  const [page, setPage] = useState(0);
  const summary = useQuery({ queryKey: ['sales-summary'], queryFn: getSalesSummary });
  const bills = useQuery({ queryKey: ['sales-bills', page], queryFn: () => getSalesBills(page) });
  return (
    <Screen>
      <Title>Sales and bills</Title>
      <Card>
        <Text style={{ color: colors.muted }}>All completed sales</Text>
        {summary.isLoading ? <Text>Loading summary…</Text> : summary.isError ? (
          <Text style={{ color: colors.danger }}>Unable to load sales summary.</Text>
        ) : (
          <View>
            <Text style={{ fontSize: 24, fontWeight: '800', color: colors.success }}>{inr(summary.data?.revenue)}</Text>
            <Text>Bills: {summary.data?.bills ?? 0}</Text>
            <Text>Items sold: {summary.data?.itemsSold ?? 0}</Text>
          </View>
        )}
      </Card>
      <FlatList data={bills.data?.content ?? []} keyExtractor={(item) => item.sessionId}
        refreshing={bills.isFetching} onRefresh={() => { bills.refetch(); summary.refetch(); }}
        ListEmptyComponent={<Text>{bills.isError ? 'Unable to load bills.' : bills.isLoading ? 'Loading bills…' : 'No completed bills yet.'}</Text>}
        renderItem={({ item }) => (
          <Card>
            <Text style={{ fontWeight: '800' }}>Bill {item.sessionId.slice(0, 6).toUpperCase()}</Text>
            <Text>{item.storeName} · {item.status}</Text>
            <Text style={{ color: colors.muted }}>{item.paidAt ? new Date(item.paidAt).toLocaleString('en-IN') : ''}</Text>
            <Text style={{ color: colors.success, fontWeight: '800' }}>{inr(item.total)}</Text>
          </Card>
        )}
        ListFooterComponent={
          <View style={{ gap: 8, paddingBottom: 16 }}>
            {page > 0 && <PrimaryButton title="Previous page" onPress={() => setPage((p) => p - 1)} />}
            {bills.data && !bills.data.last && <PrimaryButton title="Next page" onPress={() => setPage((p) => p + 1)} />}
          </View>
        } />
    </Screen>
  );
}

