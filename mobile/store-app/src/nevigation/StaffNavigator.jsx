import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import StaffWorkspaceScreen from '../staff/screens/StaffWorkspaceScreen';
import AddProductScreen from '../staff/screens/AddProductScreen';
import ScanExitScreen from '../staff/screens/ScanExitScreen';
import ExitResultScreen from '../staff/screens/ExitResultScreen';
import InventoryScreen from '../shared/screens/InventoryScreen';

const Stack = createNativeStackNavigator();
const Tab = createBottomTabNavigator();

function StaffInventory(props) {
  return <InventoryScreen {...props} canAdd />;
}

function StaffTabs() {
  return (
    <Tab.Navigator>
      <Tab.Screen name="StaffHome" component={StaffWorkspaceScreen} options={{ title: 'Home' }} />
      <Tab.Screen name="Inventory" component={StaffInventory} />
      <Tab.Screen name="ScanExit" component={ScanExitScreen} options={{ title: 'Exit scan' }} />
    </Tab.Navigator>
  );
}

export default function StaffNavigator() {
  return (
    <Stack.Navigator>
      <Stack.Screen name="StaffTabs" component={StaffTabs} options={{ headerShown: false }} />
      <Stack.Screen name="AddProduct" component={AddProductScreen} options={{ title: 'Add inventory' }} />
      <Stack.Screen name="ExitResult" component={ExitResultScreen} options={{ title: 'Exit result' }} />
    </Stack.Navigator>
  );
}
