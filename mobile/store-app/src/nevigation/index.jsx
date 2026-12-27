import { createNativeStackNavigator } from '@react-navigation/native-stack';
import StoreHomeScreen from '../screens/StoreHomeScreen';
import AdminNavigator from './AdminNavigator';
import StaffNavigator from './StaffNavigator';

const Stack = createNativeStackNavigator();

export default function StoreNavigator() {
  return (
    <Stack.Navigator>
      <Stack.Screen name="StoreHome" component={StoreHomeScreen} options={{ headerShown: false }} />
      <Stack.Screen name="AdminWorkspace" component={AdminNavigator} options={{ title: 'Admin workspace' }} />
      <Stack.Screen name="StaffWorkspace" component={StaffNavigator} options={{ title: 'Staff workspace' }} />
    </Stack.Navigator>
  );
}
