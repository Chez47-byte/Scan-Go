import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import DashboardScreen from '../admin/screens/DashboardScreen';
import SalesScreen from '../admin/screens/SalesScreen';
import StaffDirectoryScreen from '../admin/screens/StaffDirectoryScreen';
import InventoryScreen from '../shared/screens/InventoryScreen';

const Tab = createBottomTabNavigator();

export default function AdminNavigator() {
  return (
    <Tab.Navigator>
      <Tab.Screen name="Dashboard" component={DashboardScreen} />
      <Tab.Screen name="Inventory" component={InventoryScreen} />
      <Tab.Screen name="Sales" component={SalesScreen} />
      <Tab.Screen name="StaffDirectory" component={StaffDirectoryScreen} options={{ title: 'Staff directory' }} />
    </Tab.Navigator>
  );
}
